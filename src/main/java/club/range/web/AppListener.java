package club.range.web;

import club.range.db.Database;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import java.io.File;

/** При старте веб-приложения инициализирует базу данных. */
@WebListener
public class AppListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent e) {
        String path = System.getProperty("range.db");
        if (path == null) {
            String base = System.getProperty("catalina.base", System.getProperty("user.home"));
            path = new File(base, "data/range.db").getAbsolutePath();
        }
        Database.init(path);
    }
}
