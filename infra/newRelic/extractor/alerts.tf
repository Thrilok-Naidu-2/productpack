# List required Alerts->conditions/widgets
locals {

  alerts = {

    "Commit Failed Exception" = {
      title = "Commit Failed Exception"
      widget_type = "widget_line"
      query = "FROM Log SELECT count(*) WHERE ${local.filter_service} AND level='ERROR' AND message LIKE '%CommitFailedException%' SINCE 1 day ago TIMESERIES"
      threshold_duration = 300
     }

    "ERROR at Extractor" = {
      title = "ERROR at Extractor"
      widget_type = "widget_line"
      query = "FROM Log SELECT count(*) WHERE ${local.filter_service} AND level='ERROR' SINCE 1 day ago TIMESERIES"
      threshold_duration = 600
      channels = {
        prod = "grp-esdataservcies@mnscorp.onmicrosoft.com"
      }
    }

  }

}
