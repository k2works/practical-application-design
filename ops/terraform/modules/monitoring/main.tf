# 監視と通知（運用要件 4.2、インフラ設計 11 章）。アプリケーションのログから作る項目は、含まない。
# warning は確認すればよいもの、critical はすぐに対応するもの。

locals {
  gib = 1024 * 1024 * 1024

  alb = { LoadBalancer = var.load_balancer_arn_suffix }
  db  = { DBInstanceIdentifier = var.database_identifier }

  alarms = {
    # 応答時間は、主要 URL の目標（2〜3 秒）を基に、全体の p95 で見る（仮定）
    response-time-warning = {
      severity  = "warning", namespace = "AWS/ApplicationELB", metric = "TargetResponseTime", dimensions = local.alb
      statistic = null, percentile = "p95", comparison = "GreaterThanThreshold", threshold = 3, period = 300, periods = 2
    }
    response-time-critical = {
      severity  = "critical", namespace = "AWS/ApplicationELB", metric = "TargetResponseTime", dimensions = local.alb
      statistic = null, percentile = "p95", comparison = "GreaterThanThreshold", threshold = 6, period = 300, periods = 1
    }
    no-healthy-task = {
      severity   = "critical", namespace = "AWS/ApplicationELB", metric = "HealthyHostCount"
      dimensions = merge(local.alb, { TargetGroup = var.target_group_arn_suffix })
      statistic  = "Maximum", percentile = null, comparison = "LessThanThreshold", threshold = 1, period = 60, periods = 3
    }
    db-storage-warning = {
      severity  = "warning", namespace = "AWS/RDS", metric = "FreeStorageSpace", dimensions = local.db
      statistic = "Minimum", percentile = null, comparison = "LessThanThreshold"
      threshold = var.database_allocated_storage * local.gib * 0.3, period = 300, periods = 1
    }
    db-storage-critical = {
      severity  = "critical", namespace = "AWS/RDS", metric = "FreeStorageSpace", dimensions = local.db
      statistic = "Minimum", percentile = null, comparison = "LessThanThreshold"
      threshold = var.database_allocated_storage * local.gib * 0.15, period = 300, periods = 1
    }
    db-cpu = {
      severity  = "warning", namespace = "AWS/RDS", metric = "CPUUtilization", dimensions = local.db
      statistic = "Average", percentile = null, comparison = "GreaterThanThreshold", threshold = 80, period = 300, periods = 3
    }
    # バースト型の余力。なくなると遅くなる
    db-cpu-credit = {
      severity  = "warning", namespace = "AWS/RDS", metric = "CPUCreditBalance", dimensions = local.db
      statistic = "Minimum", percentile = null, comparison = "LessThanThreshold", threshold = 50, period = 300, periods = 3
    }
    # アプリケーションの接続プール（10）と作業の接続を超える増え方を見る（仮定）
    db-connections = {
      severity  = "warning", namespace = "AWS/RDS", metric = "DatabaseConnections", dimensions = local.db
      statistic = "Maximum", percentile = null, comparison = "GreaterThanThreshold", threshold = 50, period = 300, periods = 2
    }
  }

  error_rates = {
    warning  = 1
    critical = 5
  }
}

resource "aws_sns_topic" "this" {
  for_each = local.error_rates
  name     = "${var.name}-${each.key}"
}

resource "aws_sns_topic_subscription" "email" {
  for_each = {
    for pair in setproduct(keys(local.error_rates), var.alert_emails) : "${pair[0]}:${pair[1]}" => pair
  }
  topic_arn = aws_sns_topic.this[each.value[0]].arn
  protocol  = "email"
  endpoint  = each.value[1]
}

resource "aws_cloudwatch_metric_alarm" "this" {
  for_each            = local.alarms
  alarm_name          = "${var.name}-${each.key}"
  namespace           = each.value.namespace
  metric_name         = each.value.metric
  dimensions          = each.value.dimensions
  statistic           = each.value.statistic
  extended_statistic  = each.value.percentile
  comparison_operator = each.value.comparison
  threshold           = each.value.threshold
  period              = each.value.period
  evaluation_periods  = each.value.periods
  treat_missing_data  = each.key == "no-healthy-task" ? "breaching" : "notBreaching"
  alarm_actions       = [aws_sns_topic.this[each.value.severity].arn]
  ok_actions          = [aws_sns_topic.this[each.value.severity].arn]
}

# 5xx の割合。ALB が返す分と、アプリケーションが返す分を合わせる
resource "aws_cloudwatch_metric_alarm" "error_rate" {
  for_each            = local.error_rates
  alarm_name          = "${var.name}-error-rate-${each.key}"
  comparison_operator = "GreaterThanThreshold"
  threshold           = each.value
  evaluation_periods  = 1
  treat_missing_data  = "notBreaching"
  alarm_actions       = [aws_sns_topic.this[each.key].arn]
  ok_actions          = [aws_sns_topic.this[each.key].arn]

  metric_query {
    id          = "rate"
    expression  = "100 * (FILL(target, 0) + FILL(balancer, 0)) / requests"
    return_data = true
  }

  dynamic "metric_query" {
    for_each = { requests = "RequestCount", target = "HTTPCode_Target_5XX_Count", balancer = "HTTPCode_ELB_5XX_Count" }
    content {
      id = metric_query.key
      metric {
        namespace   = "AWS/ApplicationELB"
        metric_name = metric_query.value
        dimensions  = local.alb
        period      = 300
        stat        = "Sum"
      }
    }
  }
}

resource "aws_cloudwatch_metric_alarm" "certificate" {
  for_each            = { warning = 30, critical = 7 }
  alarm_name          = "${var.name}-certificate-${each.key}"
  namespace           = "AWS/CertificateManager"
  metric_name         = "DaysToExpiry"
  dimensions          = { CertificateArn = var.certificate_arn }
  statistic           = "Minimum"
  comparison_operator = "LessThanThreshold"
  threshold           = each.value
  period              = 86400
  evaluation_periods  = 1
  alarm_actions       = [aws_sns_topic.this[each.key].arn]
}

# RDS の障害、保守、バックアップの失敗の通知
resource "aws_db_event_subscription" "this" {
  name             = var.name
  sns_topic        = aws_sns_topic.this["critical"].arn
  source_type      = "db-instance"
  source_ids       = [var.database_identifier]
  event_categories = ["availability", "failure", "failover", "low storage", "maintenance", "notification"]
}

# 外形監視。サービスの外から、30 秒ごとに稼働の確認を開き、3 分続けて失敗したら知らせる
resource "aws_route53_health_check" "this" {
  fqdn              = var.domain_name
  type              = "HTTPS"
  port              = 443
  resource_path     = "/actuator/health"
  request_interval  = 30
  failure_threshold = 6
  tags              = { Name = var.name }
}

resource "aws_sns_topic" "global" {
  provider = aws.global
  name     = "${var.name}-external"
}

resource "aws_sns_topic_subscription" "global" {
  provider  = aws.global
  for_each  = toset(var.alert_emails)
  topic_arn = aws_sns_topic.global.arn
  protocol  = "email"
  endpoint  = each.value
}

resource "aws_cloudwatch_metric_alarm" "external" {
  provider            = aws.global
  alarm_name          = "${var.name}-external"
  namespace           = "AWS/Route53"
  metric_name         = "HealthCheckStatus"
  dimensions          = { HealthCheckId = aws_route53_health_check.this.id }
  statistic           = "Minimum"
  comparison_operator = "LessThanThreshold"
  threshold           = 1
  period              = 60
  evaluation_periods  = 1
  treat_missing_data  = "breaching"
  alarm_actions       = [aws_sns_topic.global.arn]
  ok_actions          = [aws_sns_topic.global.arn]
}
