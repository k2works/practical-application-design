# アプリケーションのログの event から数える監視（運用要件 4.2）。値は、アプリの「監視の出来事」と合わせる。
locals {
  log_alarms = {
    audit-failure = {
      event = "AUDIT_FAILURE", severity = "critical", threshold = 1, period = 300
    }
    # 総当たりの疑い
    login-failure = {
      event = "LOGIN_FAILURE", severity = "critical", threshold = 31, period = 600
    }
    account-locked = {
      event = "ACCOUNT_LOCKED", severity = "warning", threshold = 1, period = 300
    }
    access-denied-warning = {
      event = "ACCESS_DENIED", severity = "warning", threshold = 11, period = 3600
    }
    access-denied-critical = {
      event = "ACCESS_DENIED", severity = "critical", threshold = 51, period = 3600
    }
    import-failure = {
      event = "IMPORT_FAILURE", severity = "warning", threshold = 1, period = 300
    }
    # アプリケーションが定時に確かめる項目
    stock-inconsistent = {
      event = "STOCK_INCONSISTENT", severity = "critical", threshold = 1, period = 300
    }
    stock-short = {
      event = "STOCK_SHORT", severity = "warning", threshold = 1, period = 300
    }
    import-missing = {
      event = "IMPORT_MISSING", severity = "critical", threshold = 1, period = 300
    }
    plan-unconfirmed = {
      event = "PLAN_UNCONFIRMED", severity = "critical", threshold = 1, period = 300
    }
  }

  events = toset([for alarm in local.log_alarms : alarm.event])
}

resource "aws_cloudwatch_log_metric_filter" "this" {
  for_each       = local.events
  name           = "${var.name}-${each.key}"
  log_group_name = var.app_log_group_name
  pattern        = "{ $.event = \"${each.key}\" }"

  metric_transformation {
    name      = each.key
    namespace = var.name
    value     = "1"
  }
}

resource "aws_cloudwatch_metric_alarm" "log" {
  for_each            = local.log_alarms
  alarm_name          = "${var.name}-${each.key}"
  namespace           = var.name
  metric_name         = each.value.event
  statistic           = "Sum"
  comparison_operator = "GreaterThanOrEqualToThreshold"
  threshold           = each.value.threshold
  period              = each.value.period
  evaluation_periods  = 1
  treat_missing_data  = "notBreaching"
  alarm_actions       = [aws_sns_topic.this[each.value.severity].arn]
}
