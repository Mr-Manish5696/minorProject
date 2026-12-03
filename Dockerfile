FROM tomcat:9.0-jdk11
RUN rm -rf /usr/local/tomcat/webapps/*

COPY . /tmp/project

RUN find /tmp/project -not -path '*/.git/*' | head -60

RUN set -e; \
    WEBINF=$(find /tmp/project -type d -name WEB-INF | head -n 1); \
    test -n "$WEBINF" || (echo "ERROR: WEB-INF folder repo me nahi mila"; exit 1); \
    WEBAPP=$(dirname "$WEBINF"); \
    cp -r "$WEBAPP" /usr/local/tomcat/webapps/ROOT; \
    mkdir -p /usr/local/tomcat/webapps/ROOT/WEB-INF/classes; \
    javac -cp "/usr/local/tomcat/lib/*:/usr/local/tomcat/webapps/ROOT/WEB-INF/lib/*" \
      -d /usr/local/tomcat/webapps/ROOT/WEB-INF/classes \
      $(find /tmp/project -name "*.java")

EXPOSE 8080
CMD ["catalina.sh", "run"]