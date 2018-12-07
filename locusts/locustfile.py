from locust import HttpLocust, TaskSet, task
import json, random
import common_lib as lib

productIds = []
packIds = []

class DexTests(TaskSet):

    @task(1)
    def product_pack(self):
        lib.get_http_request(self.client, url="/api/packs/v1/dataextract")

class WebTests(TaskSet):

    def on_start(self):
        self.product_pack_listing()

    @task(3)
    def product_pack_listing(self):
        response = lib.get_http_request(self.client, url="/api/packs/v1/listing")
        if packIds.__len__() is 0:
            parsed_response = json.loads(response.content)
            for i in range(parsed_response["listing"]["size"]):
                productIds.append(parsed_response["listing"]["content"][i]["productId"])
                packIds.append(parsed_response["listing"]["content"][i]["packID"])

    @task(12)
    def product_pack_details_id(self):
        lib.get_http_request(self.client, url="/api/packs/v1/id/" + random.choice(packIds), name="/api/packs/v1/id/[id]")

    @task(4)
    def product_by_barcode(self):
        lib.get_http_request(self.client, url="/api/packs/v1/details", params={"productId": random.choice(productIds)}, name="/api/products/v1/details?productId=[productId]")

    @task(5)
    def product_pack_post_by_product_id_trade_item_format(self):
         lib.post_http_request(self.client, url="/api/packs/v1/ids", data=json.dumps({"productPackIds": productIds})

class WebsiteUser(HttpLocust):
    task_set = WebTests
    # simulated user will wait between executing each task (in ms)
    min_wait = 3000
    max_wait = 5000


class DataextractUser(HttpLocust):
    task_set = DexTests
    # simulated user will wait between executing each task (in ms)
    min_wait = 15000
    max_wait = 29000