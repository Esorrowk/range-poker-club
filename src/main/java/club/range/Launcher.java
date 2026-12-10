package club.range;

import org.apache.catalina.WebResourceRoot;
import org.apache.catalina.core.StandardContext;
import org.apache.catalina.startup.Tomcat;
import org.apache.catalina.webresources.DirResourceSet;
import org.apache.catalina.webresources.StandardRoot;

import java.io.File;

/**
 * Запуск сайта на встроенном Apache Tomcat (для разработки и защиты курсовой).
 * Запуск: ./run.sh  →  http://localhost:8080
 * <p>
 * Для промышленного варианта собирается WAR-архив (mvn package),
 * который разворачивается на внешнем Tomcat 10.1+.
 */
public class Launcher {

    public static void main(String[] args) throws Exception {
        int port = freePort(Integer.parseInt(System.getenv().getOrDefault("PORT", "8080")));
        System.setProperty("range.db", new File("data/range.db").getAbsolutePath());

        Tomcat tomcat = new Tomcat();
        tomcat.setPort(port);
        tomcat.setBaseDir(new File("target/tomcat").getAbsolutePath());
        tomcat.getConnector();

        String webapp = new File("src/main/webapp").getAbsolutePath();
        StandardContext ctx = (StandardContext) tomcat.addWebapp("", webapp);
        ctx.setParentClassLoader(Launcher.class.getClassLoader());

        // скомпилированные классы подключаются как /WEB-INF/classes
        WebResourceRoot resources = new StandardRoot(ctx);
        resources.addPreResources(new DirResourceSet(resources, "/WEB-INF/classes",
                new File("target/classes").getAbsolutePath(), "/"));
        ctx.setResources(resources);

        tomcat.start();
        System.out.println();
        System.out.println("  ♠ RANGE poker club запущен: http://localhost:" + port);
        System.out.println("    Остановить: Ctrl+C");
        System.out.println();
        tomcat.getServer().await();
    }

    /** Первый свободный порт начиная с заданного (если 8080 занят — 8081 и т.д.). */
    private static int freePort(int from) {
        for (int p = from; p < from + 20; p++) {
            try (java.net.ServerSocket s = new java.net.ServerSocket(p)) {
                s.setReuseAddress(true);
                return p;
            } catch (java.io.IOException busy) {
                System.out.println("[RANGE] Порт " + p + " занят, пробую следующий...");
            }
        }
        throw new IllegalStateException("Нет свободного порта в диапазоне " + from + "–" + (from + 19));
    }
}
