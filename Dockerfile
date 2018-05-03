# This dockerfile is to render the RAML contract as an interactive api-console

FROM alpine
MAINTAINER Steven Gonsalvez "steven.gonsalvez@mnscorp.net"

#
# install Node & Git
#
RUN apk add --update nodejs nodejs-npm git \
		&& rm -rf /var/cache/apk/*


# Install
RUN npm install -g api-console-cli

# Define working directory.
WORKDIR /data

COPY /resources/contract/raml/ /data/raml

RUN api-console build /data/raml/api.raml

EXPOSE 8081

ENTRYPOINT ["api-console", "serve", "build/"]
