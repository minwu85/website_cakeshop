package com.cakeshop.dev;

import java.io.File;
import java.nio.file.Files;
import org.apache.catalina.startup.Tomcat;

/**
 * Developer helper (only compiled with -Prun): starts the site in an embedded Tomcat 9 at
 * http://localhost:8080/cakeshop/ using the files of this project folder, so JSP changes show at once.
 * Not part of the WAR and not used in production.
 * Options: -Dport=8081  -Dcontext=/cakeshop
 */
public class DevServer {

    public static void main(String[] args) throws Exception {
        int port = Integer.getInteger("port", 8080);
        String context = System.getProperty("context", "/cakeshop");
        File webapp = new File("src/main/webapp");
        if (!webapp.isDirectory()) {
            throw new IllegalStateException("Start this from the project folder (src/main/webapp not found).");
        }
        Tomcat tomcat = new Tomcat();
        tomcat.setBaseDir(Files.createTempDirectory("cakeshop-tomcat").toString());
        tomcat.setPort(port);
        tomcat.getConnector().setProperty("compression", "on"); // gzip for text (a real Tomcat: same attribute on <Connector>)
        // Classes and resources come from target/classes via the class path; JSPs and WEB-INF/web.xml from the folder.
        tomcat.addWebapp(context, webapp.getAbsolutePath());
        tomcat.start();
        System.out.println("Cake shop running at http://localhost:" + port + context + "/  (Ctrl+C to stop)");
        tomcat.getServer().await();
    }
}
