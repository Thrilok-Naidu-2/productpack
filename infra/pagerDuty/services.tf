
data "pagerduty_escalation_policy" "escalation_policy" {
  name = "ES Escalation Policy"
}

resource "pagerduty_service" "ProductPack-web" {
  name                    = var.ProductPack-web-service
  description             = "A restful web app written in Spring Boot for exposing ProductPack domain and deployed in k8s"
  acknowledgement_timeout = 400
  escalation_policy       = data.pagerduty_escalation_policy.escalation_policy.id
  alert_creation          = "create_alerts_and_incidents"
  alert_grouping          = "time"
  alert_grouping_timeout  = 10
  incident_urgency_rule {
    type    = "constant"
    urgency = "severity_based"
  }
}

resource "pagerduty_service" "ProductPack-dex" {
  name                    = var.ProductPack-dex-service
  description             = "A restful web app for ProductPack domain deployed in k8s to push filtered database dumps to blobstorage"
  acknowledgement_timeout = 600
  escalation_policy       = data.pagerduty_escalation_policy.escalation_policy.id
  alert_creation          = "create_alerts_and_incidents"
  alert_grouping          = "time"
  alert_grouping_timeout  = 10
  incident_urgency_rule {
    type    = "constant"
    urgency = "severity_based"
  }
}


resource "pagerduty_service" "ProductPack-ext" {
  name                    = var.ProductPack-ext-service
  description             = "A Spring Boot Kafka consumer to enrich and transform ProductPack domain data from SAP with MongoAtlas as backend. Deployed in k8s"
  acknowledgement_timeout = 600
  escalation_policy       = data.pagerduty_escalation_policy.escalation_policy.id
  alert_creation          = "create_alerts_and_incidents"
  alert_grouping          = "time"
  alert_grouping_timeout  = 10
  incident_urgency_rule {
    type    = "constant"
    urgency = "severity_based"
  }
}

resource "pagerduty_service" "ProductPack-jms" {
  name                    = var.ProductPack-jms-service
  description             = "A dumb bridge between a MQ queue (refer dependentService) and a kafka topic"
  acknowledgement_timeout = 600
  escalation_policy       = data.pagerduty_escalation_policy.escalation_policy.id
  alert_creation          = "create_alerts_and_incidents"
  alert_grouping          = "time"
  alert_grouping_timeout  = 10
  incident_urgency_rule {
    type    = "constant"
    urgency = "severity_based"
  }
}


data "pagerduty_business_service" "es-business-service" {
  name = "Enterprise Services"
}

// ext -> web
resource "pagerduty_service_dependency" "serving_ProductPack_web" {
  dependency {
    dependent_service {
      id   = pagerduty_service.ProductPack-web.id
      type = "service"
    }
    supporting_service {
      id   = pagerduty_service.ProductPack-ext.id
      type = "service"
    }
  }
}

// ext -> web
resource "pagerduty_service_dependency" "serving_ProductPack_dex" {
  dependency {
    dependent_service {
      id   = pagerduty_service.ProductPack-dex.id
      type = "service"
    }
    supporting_service {
      id   = pagerduty_service.ProductPack-ext.id
      type = "service"
    }
  }
}

// ext -> jms bridge
resource "pagerduty_service_dependency" "serving_ProductPack_ext" {
  dependency {
    dependent_service {
      id   = pagerduty_service.ProductPack-ext.id
      type = "service"
    }
    supporting_service {
      id   = pagerduty_service.ProductPack-jms.id
      type = "service"
    }
  }
}

// dex -> end-consumers
resource "pagerduty_service_dependency" "serving_end_consumers_01" {
  dependency {
    dependent_service {
      id   = data.pagerduty_business_service.es-business-service.id
      type = "business_service"
    }
    supporting_service {
      id   = pagerduty_service.ProductPack-dex.id
      type = "service"
    }
  }
}

// web -> end-consumers
resource "pagerduty_service_dependency" "serving_end_consumers_02" {
  dependency {
    dependent_service {
      id   = data.pagerduty_business_service.es-business-service.id
      type = "business_service"
    }
    supporting_service {
      id   = pagerduty_service.ProductPack-web.id
      type = "service"
    }
  }
}
