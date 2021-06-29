data "pagerduty_vendor" "newrelic" {
  name = "New Relic"
}

resource "pagerduty_service_integration" "newrelic-web" {
  name    = "ProductPack WebService New Relic Channel"
  service = pagerduty_service.productpack-web.id
  vendor  = data.pagerduty_vendor.newrelic.id
}

resource "pagerduty_service_integration" "newrelic-ext" {
  name    = "ProductPack Extractor New Relic Channel"
  service = pagerduty_service.productpack-ext.id
  vendor  = data.pagerduty_vendor.newrelic.id
}

resource "pagerduty_service_integration" "newrelic-dex" {
  name    = "ProductPack DataExtract New Relic Channel"
  service = pagerduty_service.productpack-dex.id
  vendor  = data.pagerduty_vendor.newrelic.id
}

resource "pagerduty_service_integration" "newrelic-jms" {
  name    = "ProductPack JMSBridge New Relic Channel"
  service = pagerduty_service.productpack-jms.id
  vendor  = data.pagerduty_vendor.newrelic.id
}

resource "pagerduty_service_integration" "newrelic-event-generator-all" {
  name    = "ProductPack Event-generator-all New Relic Channel"
  service = pagerduty_service.productpack-event-generator-all.id
  vendor  = data.pagerduty_vendor.newrelic.id
}
