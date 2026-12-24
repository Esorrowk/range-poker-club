package club.range.web;

import club.range.dao.ClubDao;
import club.range.dao.FeedbackDao;
import club.range.dao.FranchiseDao;
import club.range.model.Feedback;
import club.range.model.FranchiseRequest;
import club.range.util.Validator;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Set;

/** Страницы «Франшиза» и «Контакты» с формами заявок. */
@WebServlet({"/franchise", "/contacts", "/rules"})
public class InfoServlet extends BaseServlet {

    private static final Set<String> PACKAGES = Set.of("Start", "Standard", "Premium");
    private static final Set<String> TOPICS = Set.of("Турниры", "Билеты и оплата", "Корпоратив", "Сотрудничество", "Другое");

    private final ClubDao clubs = new ClubDao();
    private final FranchiseDao franchise = new FranchiseDao();
    private final FeedbackDao feedback = new FeedbackDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        switch (req.getServletPath()) {
            case "/franchise" -> {
                req.setAttribute("clubs", clubs.listAll());
                render(req, resp, "franchise", "Франшиза RANGE poker club");
            }
            case "/rules" -> render(req, resp, "rules", "Правила клуба");
            default -> {
                req.setAttribute("clubs", clubs.listAll());
                render(req, resp, "contacts", "Контакты");
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if ("/franchise".equals(req.getServletPath())) franchiseRequest(req, resp);
        else if ("/contacts".equals(req.getServletPath())) feedback(req, resp);
        else notFound(resp);
    }

    private void franchiseRequest(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        FranchiseRequest f = new FranchiseRequest();
        f.setName(param(req, "name"));
        f.setPhone(param(req, "phone"));
        f.setEmail(param(req, "email"));
        f.setCity(param(req, "city"));
        f.setPackageName(param(req, "package"));
        f.setMessage(param(req, "message"));
        Validator v = new Validator()
                .required("name", f.getName(), "Как к вам обращаться?").maxLength("name", f.getName(), 60)
                .required("phone", f.getPhone(), "Укажите телефон").phone("phone", f.getPhone())
                .required("email", f.getEmail(), "Укажите e-mail").email("email", f.getEmail())
                .required("city", f.getCity(), "Укажите город").maxLength("city", f.getCity(), 40)
                .check(PACKAGES.contains(f.getPackageName()), "package", "Выберите формат франшизы")
                .maxLength("message", f.getMessage(), 1000)
                .check(req.getParameter("consent") != null, "consent", "Нужно согласие на обработку данных");
        if (v.ok()) {
            franchise.create(f);
            flash(req, "success", "Заявка отправлена! Менеджер по развитию свяжется с вами в течение 1 рабочего дня.");
            redirect(req, resp, "/franchise#form");
            return;
        }
        req.setAttribute("errors", v.getErrors());
        req.setAttribute("clubs", clubs.listAll());
        render(req, resp, "franchise", "Франшиза RANGE poker club");
    }

    private void feedback(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Feedback f = new Feedback();
        f.setName(param(req, "name"));
        f.setEmail(param(req, "email"));
        f.setTopic(param(req, "topic"));
        f.setMessage(param(req, "message"));
        Validator v = new Validator()
                .required("name", f.getName(), "Представьтесь, пожалуйста").maxLength("name", f.getName(), 60)
                .required("email", f.getEmail(), "Укажите e-mail для ответа").email("email", f.getEmail())
                .check(TOPICS.contains(f.getTopic()), "topic", "Выберите тему")
                .required("message", f.getMessage(), "Напишите сообщение").maxLength("message", f.getMessage(), 2000);
        if (v.ok()) {
            feedback.create(f);
            flash(req, "success", "Спасибо! Мы ответим на " + f.getEmail() + " в ближайшее время.");
            redirect(req, resp, "/contacts#form");
            return;
        }
        req.setAttribute("errors", v.getErrors());
        req.setAttribute("clubs", clubs.listAll());
        render(req, resp, "contacts", "Контакты");
    }
}
