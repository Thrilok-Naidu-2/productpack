# List required Alerts->conditions/widgets
locals {

  alerts = {

    "Commit Failed Exception" = {
          title = "Commit Failed Exception"
          widget_type = "widget_line"
          query = "FROM Log SELECT count(*) WHERE ${local.filter_service} AND level='ERROR' AND message LIKE '%CommitFailedException%' SINCE 1 day ago TIMESERIES"
     }

    "ERROR at Dataextract" = {
      title = "ERROR at Dataextract"
      query = "FROM Log SELECT count(*) where ${local.filter_service} AND level='ERROR' SINCE 1 day ago TIMESERIES"
    }

  }

}
