
|  Webservice: Job |  Status |
|---|---|
| Unit and Acceptance Test  | [![concourse-mainframeservices.platform.mnscorp.net](https://concourse-mainframeservices.platform.mnscorp.net/api/v1/teams/mainframeservices/pipelines/productpack-service-webservice/jobs/unit-and-acceptance-test/badge)](https://concourse-mainframeservices.platform.mnscorp.net/?groups=mainframeservices)|
| Integration Test  | [![concourse-mainframeservices.platform.mnscorp.net](https://concourse-mainframeservices.platform.mnscorp.net/api/v1/teams/mainframeservices/pipelines/productpack-service-webservice/jobs/Integration-test/badge)](https://concourse-mainframeservices.platform.mnscorp.net/?groups=mainframeservices)  |
| Docker Push  | [![concourse-mainframeservices.platform.mnscorp.net](https://concourse-mainframeservices.platform.mnscorp.net/api/v1/teams/mainframeservices/pipelines/productpack-service-webservice/jobs/build-and-push-docker-image/badge)](https://concourse-mainframeservices.platform.mnscorp.net/?groups=mainframeservices)  |
| Kubernetes Deploy  | [![concourse-mainframeservices.platform.mnscorp.net](https://concourse-mainframeservices.platform.mnscorp.net/api/v1/teams/mainframeservices/pipelines/productpack-service-webservice/jobs/deploy-to-kube-test/badge)](https://concourse-mainframeservices.platform.mnscorp.net/?groups=mainframeservices)  |


###### Pull Request Status
| app | status|
|---|---|
| webservice | [![concourse-mainframeservices.platform.mnscorp.net](https://concourse-mainframeservices.platform.mnscorp.net/api/v1/teams/mainframeservices/pipelines/productpack-service-webservice/jobs/test-prs/badge)](https://concourse-mainframeservices.platform.mnscorp.net/?groups=mainframeservices) |
| extractor | [![concourse-mainframeservices.platform.mnscorp.net](https://concourse-mainframeservices.platform.mnscorp.net/api/v1/teams/mainframeservices/pipelines/productpack-service-extractor/jobs/test-prs/badge)](https://concourse-mainframeservices.platform.mnscorp.net/?groups=mainframeservices) |
| dataextract | [![concourse-mainframeservices.platform.mnscorp.net](https://concourse-mainframeservices.platform.mnscorp.net/api/v1/teams/mainframeservices/pipelines/productpack-service-dataextract/jobs/test-prs/badge)](https://concourse-mainframeservices.platform.mnscorp.net/?groups=mainframeservices) |

###### Merge Status
[![concourse-mainframeservices.platform.mnscorp.net](https://concourse-mainframeservices.platform.mnscorp.net/api/v1/teams/mainframeservices/pipelines/productpack-service-webservice/jobs/test-pr-merge/badge)](https://concourse-mainframeservices.platform.mnscorp.net/?groups=mainframeservices)


# productpack-service
Service to hold the productpacks.
- Domain group : Merchandise

## Setup
This service uses Java, Gradle, and MongoDB.

#### Git hooks
You need to install the git hooks found in git/hooks into your own machine.  Do this by copying the hooks into the .git/hooks folder.  
```
# Navigate to the root folder of the project
cp -R git/hooks/ .git/hooks/
```
Git should then pick them up automatically.  If it is not, check they are executable.  The hooks provide two aims.  One is to automatically update the JIRA_ID.txt file with the issue number found in the commit message. It can then be used in the Concourse pipeline.
The aim of the pre-commit hook is to run checkstyle on the code. It uses our custom xml to perform the check and will fail the commit if there are any breaches. You will need to set some git config commands.
```
git config --add checkstyle.jar config/checkstyle/checkstyle-7.5.1-all.jar
git config --add checkstyle.checkfile config/checkstyle/checkstyle.xml
```
#### Checkstyle/Codestyle
The project specific checkstyle/code style config can be found in the config folder.  For help on how to apply this in your IDE use [this](https://confluence.devops.mnscorp.net/display/EE/Checkstyle+with+IDEA) page.

## Build & Deploy
Kick off the build for all submodules (from the root folder) as `./gradlew <module>:build`. Example: `./gradlew webservice:build`

## Run (web service)
To run the web service via the command line navigate to the root folder and type `./gradlew webservice:bootRun`. This script will use gradle if it is already on your machine, otherwise it will download it. The gradle task bootRun will compile, run unit tests, and start the server. You can then navigate to [http://localhost:8080](http://localhost:8080).

### Module Description
- Extractor    : Extracts the required data from SAP coming through the jms bridge which is later processed and stored in Mongodb.
  - Kafka Topic  : prod-I0016
  - SAP interface: i0016
- Data Extract : Calls the API of the data extract required. A Json message response, with information about the status of data extraction process and the json response link is returned.
- Webservice   : Exposes the data from Mongodb to the other enterprise service consumers.
- Api Console  : Provides users with user interface controls and displays the webservice endpoints of the application along with schema and the sample data.

### Tests (web service)
To run the Unit Tests type `./gradlew webservice:test`. These are standalone tests. The controller tests check output against the expected schema.
<br>
To run the Acceptance Tests type `./gradlew webservice:acceptanceTest`. These tests start up a server, and use mocked classes.
<br>
To run the Integration Tests type `./gradlew webservice:integrationTest`. These tests are for the whole system. They require a locally running MongoDb instance. The setup adds data to the database, then tests through the API that everything is as expected.

### To Specify VM parameters in gradle

```
gradle integrationTest -Dspring.profiles.active=prod --debug

gradlew test integrationTest acceptanceTest -PprojVersion=1.0.0 -Dspring.profiles.active=prod dockerPushImage

```

### Endpoints
- This service uses Swagger. Once the app is running navigate to [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- Navigate to the project root to view the basic UI.
- For git information on the current build visit [http://localhost:8080/info](http://localhost:8080/info)
- Concourse pipeline found [here](https://concourse-mainframeservices.platform.mnscorp.net/teams/mainframeservices/pipelines/productpack-service).
- Concourse results for productpack service stack test found [here](https://concourse-mainframeservices.platform.mnscorp.net/teams/mainframeservices/pipelines/productpack-service-webservice/jobs/StackTest-dev)
<hr>

#### Further Information
For more information visit the [Confluence](https://confluence.devops.mnscorp.net/display/SER/Enterprise+Services+Development) page.
Any questions, email the team at *grp-mainframeservicesteam@mnscorp.onmicrosoft.com*

## PR check
