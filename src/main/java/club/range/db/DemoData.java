package club.range.db;

import club.range.dao.ClubDao;
import club.range.dao.FeedbackDao;
import club.range.dao.FranchiseDao;
import club.range.dao.PackageDao;
import club.range.dao.RegistrationDao;
import club.range.dao.TournamentDao;
import club.range.dao.TransactionDao;
import club.range.dao.UserDao;
import club.range.model.ChipPackage;
import club.range.model.Club;
import club.range.model.Feedback;
import club.range.model.FranchiseRequest;
import club.range.model.Tournament;
import club.range.model.User;
import club.range.service.TournamentService;
import club.range.util.Dates;
import club.range.util.PasswordHasher;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Наполнение пустой базы демонстрационными данными: клубы, пакеты фишек,
 * игроки, прошедшие турниры с результатами и предстоящие турниры.
 * <p>
 * Тестовые учётные записи:
 *   admin@range.club  / admin123   — администратор
 *   player@range.club / player123  — игрок с историей турниров
 *   (остальные демо-игроки: пароль player123)
 */
final class DemoData {

    private static final String DEMO_PASSWORD = "player123";

    private final Random rnd = new Random(42);
    private final UserDao users = new UserDao();
    private final TransactionDao tx = new TransactionDao();
    private final RegistrationDao regs = new RegistrationDao();
    private final TournamentDao tournaments = new TournamentDao();

    private final Map<Integer, Integer> balance = new HashMap<>();
    private final Map<Integer, Integer> rating = new HashMap<>();
    private final Map<Integer, Double> skill = new HashMap<>();
    private final List<Integer> clubIds = new ArrayList<>();
    private ChipPackage topUpPackage;
    private int topUpPackageId;

    private DemoData() { }

    static void load() {
        Database.inTransaction(() -> {
            new DemoData().run();
            return null;
        });
        System.out.println("[RANGE] Загружены демонстрационные данные");
    }

    private void run() {
        clubs();
        packages();
        List<Integer> players = players();
        finishedTournaments(players);
        upcomingTournaments(players);
        requests();
        // итоговый баланс и рейтинг
        balance.forEach((id, b) -> Jdbc.update("UPDATE users SET chip_balance = ? WHERE id = ?", b, id));
        rating.forEach((id, r) -> Jdbc.update("UPDATE users SET rating = ? WHERE id = ?", r, id));
    }

    // ------------------------------------------------------------------

    private void clubs() {
        ClubDao dao = new ClubDao();
        clubIds.add(dao.create(club("Санкт-Петербург", "Невский проспект, 88, 2 этаж", "+7 (812) 555-01-88",
                "Ежедневно 16:00–02:00", true, false)));
        clubIds.add(dao.create(club("Санкт-Петербург", "Большой проспект П.С., 37", "+7 (812) 555-02-37",
                "Пт–Вс 17:00–03:00", false, false)));
        clubIds.add(dao.create(club("Москва", "ул. Покровка, 17, стр. 1", "+7 (495) 555-17-17",
                "Ежедневно 15:00–03:00", false, true)));
        clubIds.add(dao.create(club("Казань", "ул. Баумана, 44", "+7 (843) 555-44-00",
                "Ср–Вс 17:00–01:00", false, true)));
        clubIds.add(dao.create(club("Екатеринбург", "ул. Вайнера, 9а", "+7 (343) 555-09-09",
                "Чт–Вс 18:00–02:00", false, true)));
    }

    private static Club club(String city, String address, String phone, String hours, boolean main, boolean fr) {
        Club c = new Club();
        c.setCity(city);
        c.setAddress(address);
        c.setPhone(phone);
        c.setHours(hours);
        c.setMain(main);
        c.setFranchise(fr);
        return c;
    }

    private void packages() {
        PackageDao dao = new PackageDao();
        dao.create(pack("Старт", 1000, 0, 990, "Хватит на первый турнир и знакомство с клубом", false));
        dao.create(pack("Игрок", 3000, 300, 2790, "Пара турниров в неделю + бонус 10%", false));
        topUpPackage = pack("Турнирный", 6000, 1000, 4990, "Самый популярный выбор постоянных игроков", true);
        topUpPackageId = dao.create(topUpPackage);
        dao.create(pack("Сезон", 15000, 3500, 11990, "Весь игровой сезон: максимальная выгода и бонус 23%", false));
    }

    private static ChipPackage pack(String name, int chips, int bonus, int price, String descr, boolean popular) {
        ChipPackage p = new ChipPackage();
        p.setName(name);
        p.setChips(chips);
        p.setBonusChips(bonus);
        p.setPriceRub(price);
        p.setDescription(descr);
        p.setPopular(popular);
        return p;
    }

    // ------------------------------------------------------------------

    private List<Integer> players() {
        LocalDateTime joined = LocalDateTime.now().minusDays(95).withHour(12).withMinute(0).withSecond(0);

        User admin = user("admin@range.club", "RangeAdmin", "Администратор RANGE", "+7 (812) 555-01-88",
                "Санкт-Петербург", "ADMIN", "admin123");
        int adminId = users.create(admin);
        setCreated(adminId, joined.minusDays(30));

        String[][] data = {
                // email, nickname, ФИО, город, «сила игры»
                {"player@range.club", "RiverKing", "Алексей Смирнов", "Санкт-Петербург", "0.66"},
                {"m.volkova@mail.ru", "QueenOfHearts", "Мария Волкова", "Санкт-Петербург", "0.72"},
                {"d.orlov@yandex.ru", "BluffMaster", "Дмитрий Орлов", "Санкт-Петербург", "0.70"},
                {"a.kim@gmail.com", "AceKim", "Анна Ким", "Москва", "0.66"},
                {"i.petrov@mail.ru", "IvanTheNuts", "Иван Петров", "Санкт-Петербург", "0.62"},
                {"e.sokolova@yandex.ru", "Ekaterina", "Екатерина Соколова", "Казань", "0.58"},
                {"n.fedorov@gmail.com", "FoldEquity", "Никита Фёдоров", "Санкт-Петербург", "0.55"},
                {"s.morozov@mail.ru", "Sergei_AK", "Сергей Морозов", "Москва", "0.52"},
                {"o.lebedeva@yandex.ru", "OlgaAllIn", "Ольга Лебедева", "Санкт-Петербург", "0.50"},
                {"p.kozlov@gmail.com", "PavelPocket", "Павел Козлов", "Екатеринбург", "0.47"},
                {"v.novikov@mail.ru", "VladCheck", "Владислав Новиков", "Санкт-Петербург", "0.44"},
                {"t.egorova@yandex.ru", "TanyaTurn", "Татьяна Егорова", "Санкт-Петербург", "0.41"},
                {"r.pavlov@gmail.com", "RomanRaise", "Роман Павлов", "Казань", "0.38"},
                {"k.semenov@mail.ru", "Kirill777", "Кирилл Семёнов", "Санкт-Петербург", "0.35"},
                {"a.belova@yandex.ru", "AlinaFlop", "Алина Белова", "Москва", "0.32"},
                {"g.titov@gmail.com", "GlebGrinder", "Глеб Титов", "Санкт-Петербург", "0.30"},
        };
        List<Integer> ids = new ArrayList<>();
        for (int i = 0; i < data.length; i++) {
            String[] d = data[i];
            String phone = String.format("+7 (9%02d) %03d-%02d-%02d", 10 + i, 100 + rnd.nextInt(900), rnd.nextInt(100), rnd.nextInt(100));
            int id = users.create(user(d[0], d[1], d[2], phone, d[3], "PLAYER", DEMO_PASSWORD));
            LocalDateTime created = joined.plusDays(i * 2L);
            setCreated(id, created);
            skill.put(id, Double.parseDouble(d[4]));
            rating.put(id, 1000);
            balance.put(id, 0);
            credit(id, 500, "BONUS", "Приветственный бонус RANGE", created);
            ids.add(id);
        }
        return ids;
    }

    private static User user(String email, String nick, String name, String phone, String city,
                             String role, String password) {
        User u = new User();
        u.setEmail(email);
        u.setNickname(nick);
        u.setFullName(name);
        u.setPhone(phone);
        u.setCity(city);
        u.setRole(role);
        u.setPasswordHash(PasswordHasher.hash(password));
        return u;
    }

    private static void setCreated(int userId, LocalDateTime t) {
        Jdbc.update("UPDATE users SET created_at = ? WHERE id = ?", Dates.toDb(t), userId);
    }

    private void credit(int userId, int amount, String type, String descr, LocalDateTime at) {
        balance.merge(userId, amount, Integer::sum);
        tx.addAt(userId, amount, type, descr, Dates.toDb(at));
    }

    /** Если фишек не хватает на взнос — игрок покупает пакет «Турнирный». */
    private void ensureBalance(int userId, int needed, LocalDateTime at) {
        while (balance.get(userId) < needed) {
            LocalDateTime t = at.minusHours(2 + rnd.nextInt(30));
            boolean card = rnd.nextInt(3) > 0;
            int orderId = Jdbc.insert("""
                    INSERT INTO orders (user_id, package_id, chips, amount_rub, payment_method, card_last4, status, created_at)
                    VALUES (?, ?, ?, ?, ?, ?, 'PAID', ?)""",
                    userId, topUpPackageId, topUpPackage.getTotalChips(), topUpPackage.getPriceRub(),
                    card ? "CARD" : "SBP", card ? String.format("%04d", rnd.nextInt(10000)) : null, Dates.toDb(t));
            credit(userId, topUpPackage.getTotalChips(), "PURCHASE",
                    "Пакет «Турнирный», заказ " + String.format("R-%06d", orderId), t);
        }
    }

    // ------------------------------------------------------------------

    private static final String[][] SERIES = {
            {"RANGE Weekly Classic", "FREEZEOUT", "1000", "20000"},
            {"Knockout Night", "KNOCKOUT", "1500", "25000"},
            {"Deepstack Sunday", "DEEPSTACK", "2000", "40000"},
            {"Friday Turbo", "TURBO", "500", "10000"},
            {"Новичковый турнир", "FREEZEOUT", "500", "15000"},
            {"Main Event сезона", "DEEPSTACK", "3000", "50000"},
    };

    private Tournament tournament(String[] s, LocalDateTime start, int max, String status, int clubIdx, String suffix) {
        Tournament t = new Tournament();
        t.setTitle(s[0] + suffix);
        t.setFormat(s[1]);
        t.setBuyIn(Integer.parseInt(s[2]));
        t.setStartingStack(Integer.parseInt(s[3]));
        t.setMaxPlayers(max);
        t.setStartAt(Dates.toDb(start));
        t.setStatus(status);
        t.setClubId(clubIds.get(clubIdx));
        t.setDescription(switch (s[1]) {
            case "KNOCKOUT" -> "Турнир с наградой за каждого выбитого соперника: +15 очков рейтинга за нокаут. "
                    + "Уровни блайндов по 15 минут, поздняя регистрация — 4 уровня.";
            case "DEEPSTACK" -> "Глубокие стеки и 25-минутные уровни — для тех, кто любит постфлоп-игру. "
                    + "Перерыв на ужин после 6-го уровня.";
            case "TURBO" -> "Быстрый формат после рабочей недели: уровни по 10 минут, турнир длится около 3 часов.";
            default -> "Классический турнир без повторных входов. Уровни по 20 минут, поздняя регистрация — 3 уровня.";
        });
        return t;
    }

    private void finishedTournaments(List<Integer> players) {
        int demo = players.get(0);
        LocalDate today = LocalDate.now();
        int count = 14;
        for (int i = 0; i < count; i++) {
            LocalDate day = today.minusDays(66 - i * 5L);
            String[] s = SERIES[i % SERIES.length];
            if (i == count - 1) s = SERIES[5];
            LocalDateTime start = LocalDateTime.of(day, LocalTime.of(19, 0));
            int field = 8 + rnd.nextInt(7);                 // 8–14 участников
            int max = Math.max(field, 18 + rnd.nextInt(3) * 6);
            int clubIdx = rnd.nextInt(4) == 0 ? 1 : 0;
            Tournament t = tournament(s, start, max, "FINISHED", clubIdx, "");
            int tid = tournaments.create(t);

            // состав: демо-игрок почти всегда участвует
            List<Integer> pool = new ArrayList<>(players.subList(1, players.size()));
            Collections.shuffle(pool, rnd);
            List<Integer> field_ = new ArrayList<>();
            if (i % 6 != 3) field_.add(demo);
            for (int p : pool) if (field_.size() < field) field_.add(p);

            // регистрация и взносы
            Map<Integer, Integer> regIds = new HashMap<>();
            for (int uid : field_) {
                LocalDateTime regAt = start.minusDays(1 + rnd.nextInt(4)).withHour(10 + rnd.nextInt(12));
                ensureBalance(uid, t.getBuyIn(), regAt);
                credit(uid, -t.getBuyIn(), "BUYIN", "Взнос: " + t.getTitle(), regAt);
                regs.createAt(tid, uid, Dates.toDb(regAt));
            }
            for (var r : regs.listByTournament(tid)) regIds.put(r.getUserId(), r.getId());

            // места: «сила игры» + случайность
            Map<Integer, Double> score = new HashMap<>();
            for (int uid : field_) score.put(uid, skill.get(uid) + rnd.nextGaussian() * 0.30);
            List<Integer> order = new ArrayList<>(field_);
            order.sort(Comparator.comparingDouble(score::get).reversed());

            // нокауты: каждого выбывшего выбивает кто-то из занявших место выше
            Map<Integer, Integer> ko = new HashMap<>();
            for (int pos = order.size() - 1; pos >= 1; pos--) {
                int killer = order.get(rnd.nextInt(pos));
                ko.merge(killer, 1, Integer::sum);
            }
            for (int pos = 0; pos < order.size(); pos++) {
                int uid = order.get(pos);
                int place = pos + 1;
                int k = ko.getOrDefault(uid, 0);
                int points = TournamentService.calcPoints(place, field, k, t.getFormat());
                regs.setResult(regIds.get(uid), place, k, points);
                rating.merge(uid, points, Integer::sum);
            }
        }
    }

    private void upcomingTournaments(List<Integer> players) {
        int demo = players.get(0);
        LocalDate today = LocalDate.now();
        int[][] plan = {
                // смещение в днях, серия, час, клуб, мест
                {1, 0, 19, 0, 27}, {2, 3, 20, 0, 18}, {4, 1, 19, 0, 27}, {6, 2, 15, 0, 36},
                {8, 4, 18, 1, 18}, {10, 0, 19, 2, 27}, {13, 1, 19, 0, 27}, {17, 5, 14, 0, 54},
        };
        for (int i = 0; i < plan.length; i++) {
            int[] p = plan[i];
            LocalDateTime start = LocalDateTime.of(today.plusDays(p[0]), LocalTime.of(p[2], 0));
            String suffix = p[3] == 2 ? " · Москва" : "";
            Tournament t = tournament(SERIES[p[1]], start, p[4], "OPEN", p[3], suffix);
            int tid = tournaments.create(t);

            List<Integer> pool = new ArrayList<>(players.subList(1, players.size()));
            Collections.shuffle(pool, rnd);
            int n = Math.min(p[4] - 2, 3 + rnd.nextInt(9));
            List<Integer> field = new ArrayList<>(pool.subList(0, n));
            if (i == 0 || i == 3 || i == 7) field.add(0, demo);
            for (int uid : field) {
                LocalDateTime regAt = LocalDateTime.now().minusHours(1 + rnd.nextInt(72));
                ensureBalance(uid, t.getBuyIn(), regAt);
                credit(uid, -t.getBuyIn(), "BUYIN", "Взнос: " + t.getTitle(), regAt);
                regs.createAt(tid, uid, Dates.toDb(regAt));
            }
        }
    }

    private void requests() {
        FranchiseDao fd = new FranchiseDao();
        FranchiseRequest f1 = new FranchiseRequest();
        f1.setName("Артём Васильев");
        f1.setPhone("+7 (913) 555-21-12");
        f1.setEmail("artem.v@example.com");
        f1.setCity("Новосибирск");
        f1.setPackageName("Standard");
        f1.setMessage("Есть помещение 160 м² в центре, хочу обсудить сроки запуска.");
        fd.create(f1);
        FranchiseRequest f2 = new FranchiseRequest();
        f2.setName("Ирина Захарова");
        f2.setPhone("+7 (987) 555-44-90");
        f2.setEmail("i.zakharova@example.com");
        f2.setCity("Нижний Новгород");
        f2.setPackageName("Start");
        f2.setMessage("Интересует формат клуба при антикафе.");
        int id2 = fd.create(f2);
        fd.setStatus(id2, "IN_WORK");

        FeedbackDao fb = new FeedbackDao();
        Feedback m = new Feedback();
        m.setName("Олег");
        m.setEmail("oleg@example.com");
        m.setTopic("Турниры");
        m.setMessage("Планируете ли вы турниры по выходным днём? Вечером не всегда получается.");
        fb.create(m);
        Feedback m2 = new Feedback();
        m2.setName("Светлана");
        m2.setEmail("sveta@example.com");
        m2.setTopic("Корпоратив");
        m2.setMessage("Хотим провести корпоративный турнир на 20 человек в январе. Какие условия?");
        fb.create(m2);
    }
}
