FROM tomcat:9.0-jdk11
RUN rm -rf /usr/local/tomcat/webapps/*

COPY . /tmp/project

RUN find /tmp/project -not -path '*/.git/*' | head -60

# 1) WEB-INF dhoondo, ROOT me copy karo, aur Java files compile karo
RUN set -e; \
    WEBINF=$(find /tmp/project -type d -name WEB-INF | head -n 1); \
    test -n "$WEBINF" || (echo "ERROR: WEB-INF folder repo me nahi mila"; exit 1); \
    WEBAPP=$(dirname "$WEBINF"); \
    cp -r "$WEBAPP" /usr/local/tomcat/webapps/ROOT; \
    mkdir -p /usr/local/tomcat/webapps/ROOT/WEB-INF/classes; \
    javac -cp "/usr/local/tomcat/lib/*:/usr/local/tomcat/webapps/ROOT/WEB-INF/lib/*" \
      -d /usr/local/tomcat/webapps/ROOT/WEB-INF/classes \
      $(find /tmp/project -name "*.java")

# 2) JSTL 1.2.5 (Tomcat 9 ke liye javax wali) add karo
RUN set -e; \
    LIB=/usr/local/tomcat/webapps/ROOT/WEB-INF/lib; \
    curl -fsSL -o $LIB/taglibs-standard-spec-1.2.5.jar \
      https://repo1.maven.org/maven2/org/apache/taglibs/taglibs-standard-spec/1.2.5/taglibs-standard-spec-1.2.5.jar; \
    curl -fsSL -o $LIB/taglibs-standard-impl-1.2.5.jar \
      https://repo1.maven.org/maven2/org/apache/taglibs/taglibs-standard-impl/1.2.5/taglibs-standard-impl-1.2.5.jar; \
    echo "=== JSTL jars check ==="; \
    ls -l $LIB | grep -i taglibs

# 3) Cleanup: servlet-api.jar (Tomcat ke saath conflict) aur private files hatao
RUN rm -f /usr/local/tomcat/webapps/ROOT/WEB-INF/lib/servlet-api.jar; \
    rm -rf /usr/local/tomcat/webapps/ROOT/.git \