FROM tomcat:9.0-jdk11

ENV JAVA_OPTS="-XX:MaxRAMPercentage=70 -Djava.net.preferIPv4Stack=true"

RUN rm -rf /usr/local/tomcat/webapps/* \
 && sed -i 's/port="8005"/port="-1"/' /usr/local/tomcat/conf/server.xml

COPY . /tmp/project

RUN set -e; \
    WEBINF=$(find /tmp/project -type d -name WEB-INF | head -n 1); \
    test -n "$WEBINF" || (echo "ERROR: WEB-INF folder repo me nahi mila"; exit 1); \
    WEBAPP=$(dirname "$WEBINF"); \
    cp -r "$WEBAPP" /usr/local/tomcat/webapps/ROOT; \
    mkdir -p /usr/local/tomcat/webapps/ROOT/WEB-INF/classes; \
    javac -cp "/usr/local/tomcat/lib/*:/usr/local/tomcat/webapps/ROOT/WEB-INF/lib/*" \
      -d /usr/local/tomcat/webapps/ROOT/WEB-INF/classes \
      $(find /tmp/project -name "*.java")

RUN set -e; \
    ROOT=/usr/local/tomcat/webapps/ROOT; \
    rm -f $ROOT/WEB-INF/lib/servlet-api.jar \
          $ROOT/WEB-INF/lib/jasper.jar \
          $ROOT/WEB-INF/lib/jasper-el.jar; \
    rm -rf $ROOT/WEB-INF/src $ROOT/.git /tmp/project

EXPOSE 8080
CMD ["catalina.sh", "run"]