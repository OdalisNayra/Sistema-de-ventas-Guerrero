FROM tomcat:11.0.29-jre25-temurin

# Eliminar aplicaciones predeterminadas de Tomcat
RUN rm -rf /usr/local/tomcat/webapps/*

# Copiar el WAR generado previamente por NetBeans
COPY dist/VENTAS_GUERRERO.war /usr/local/tomcat/webapps/ROOT.war

EXPOSE 8080

CMD ["catalina.sh", "run"]