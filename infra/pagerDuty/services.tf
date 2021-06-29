
data "pagerduty_escalation_policy" "escalation_policy" {
  name = "ES Escalation Policy"
}

resource "pagerduty_service" "productpack-web" {
  name                    = var.productpack-web-service
  description             = "A restful web app written in Spring Boot for exposing productpack domain and deployed in k8s"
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

resource "pagerduty_service" "productpack-dex" {
  name                    = var.productpack-dex-service
  description             = "A restful web app for productpack domain deployed in k8s to push filtered database dumps to blobstorage"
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


resource "pagerduty_service" "productpack-ext" {
  name                    = var.productpack-ext-service
  description             = "A Spring Boot Kafka consumer to enrich and transform productpack domain data from SAP with MongoAtlas as backend. Deployed in k8s"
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

resource "pagerduty_service" "productpack-jms" {
  name                    = var.productpack-jms-service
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

resource "pagerduty_service" "productpack-event-generator-all" {
  name                    = var.productpack-event-generator-all-service
  description             = "A Spring Boot application to generate kafka events when there is any change. Deployed in k8s"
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
resource "pagerduty_service_dependency" "serving_productpack_web" {
  dependency {
    dependent_service {
      id   = pagerduty_service.productpack-web.id
      type = "service"
    }
    supporting_service {
      id   = pagerduty_service.productpack-ext.id
      type = "service"
    }
  }
}

// ext -> web
resource "pagerduty_service_dependency" "serving_productpack_dex" {
  dependency {
    dependent_service {
      id   = pagerduty_service.productpack-dex.id
      type = "service"
    }
    supporting_service {
      id   = pagerduty_service.productpack-ext.id
      type = "service"
    }
  }
}

// ext -> event-generator-all
resource "pagerduty_service_dependency" "serving_productpack_event-generator-all" {
  dependency {
    dependent_service {
      id   = pagerduty_service.productpack-event-generator-all.id
      type = "service"
    }
    supporting_service {
      id   = pagerduty_service.productpack-ext.id
      type = "service"
    }
  }
}

// ext -> jms bridge
resource "pagerduty_service_dependency" "serving_productpack_ext" {
  dependency {
    dependent_service {
      id   = pagerduty_service.productpack-ext.id
      type = "service"
    }
    supporting_service {
      id   = pagerduty_service.productpack-jms.id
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
      id   = pagerduty_service.productpack-dex.id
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
      id   = pagerduty_service.productpack-web.id
      type = "service"
    }
  }
}

// event-generator-all -> end-consumers
resource "pagerduty_service_dependency" "serving_end_consumers_03" {
  dependency {
    dependent_service {
      id   = data.pagerduty_business_service.es-business-service.id
      type = "business_service"
    }
    supporting_service {
      id   = pagerduty_service.productpack-event-generator-all.id
      type = "service"
    }
  }
}
