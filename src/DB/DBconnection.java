package DB;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.logging.Logger;
import java.util.logging.Level;

public class DBconnection implements AutoCloseable {
    /*
    بيعمل implements AutoCloseable → يعني الكلاس يقدر يتقفل أوتوماتيك بمجرد ما يخلص (مفيد مع قاعدة البيانات).

لما تستخدمه في try-with-resources → بعد ما يخلص الكود، هيستدعي close() أوتوماتيك ويقفل الكونكشن.
     */
    private static final Logger logger = Logger.getLogger(DBconnection.class.getName());
    /*
    هنا بنستخدم Logger من Java عشان نسجل Logs (Errors, Info, Warnings...).

بدل ما نطبع بـ System.out.println، الـ logger بيدينا تحكم أكتر.
     */
    /*
    Logger

Logger ده كلاس في Java موجود في مكتبة java.util.logging.

وظيفته إنه يسجل رسائل Log (زي errors, warnings, معلومات للتتبع debugging...).

بدل ما تكتب:

System.out.println("Error حصل هنا");


بتكتب:

logger.severe("Error حصل هنا");
     */

    // Support Docker environment variables with fallback to localhost
    private static final String HOST = System.getenv("DB_HOST") != null ? System.getenv("DB_HOST") : "localhost";
    /*
    هنا الكود بيشوف:

لو فيه Environment Variable باسم DB_HOST (زي في Docker) → يستخدمه.

لو مش موجود → fallback لـ "localhost".
     */
    private static final String PORT = System.getenv("DB_PORT") != null ? System.getenv("DB_PORT") : "3306";
    private static final String DATABASE = System.getenv("DB_NAME") != null ? System.getenv("DB_NAME") : "CafeteriaDB";
    private static final String USER = System.getenv("DB_USER") != null ? System.getenv("DB_USER") : "root";
    private static final String PASSWORD = System.getenv("DB_PASSWORD") != null ? System.getenv("DB_PASSWORD") : "1882005Mm$";

    private static final String URL = "jdbc:mysql://" + HOST + ":" + PORT + "/" + DATABASE;
    //بيبني JDBC connection URL اللي هنوصّل بيه MySQL.

    private Connection con;
    /*
    ده Object من نوع Connection (من مكتبة JDBC).

هو اللي بيخلي البرنامج يفتح قناة اتصال مع قاعدة البيانات.
     */

    public DBconnection() {
        connect();
        /*
        ده الكونستركتور بتاع الكلاس DBconnection.

يعني أول ما تعمل:

DBconnection db = new DBconnection();


هيتنادى الكونستركتور ده، وبالتالي هينادي الميثود connect() عشان يفتح اتصال بالداتابيز.
         */



    }

    private void connect() {
        try {
            // Explicitly load the MySQL JDBC driver
            Class.forName("com.mysql.cj.jdbc.Driver");
            /*
            دي سطر بيعمل تحميل (Load) للـ JDBC Driver بتاع MySQL.

السطر ده بيقول للـ JVM: "هات الكلاس اللي مسؤول عن التعامل مع MySQL" (وهو com.mysql.cj.jdbc.Driver).
             */
            con = DriverManager.getConnection(URL, USER, PASSWORD);
            /*
            هنا بنستخدم DriverManager عشان نفتـح Connection مع قاعدة البيانات.

URL → بيحتوي على: jdbc:mysql://HOST:PORT/DATABASE.

USER → اسم المستخدم بتاع MySQL (زي root).

PASSWORD → الباسورد.

لو الاتصال نجح → هيتخزن الـ Connection في المتغير con.
             */
        } catch (ClassNotFoundException e) {
            /*
            لو السطر الأول (Class.forName) فشل → ده معناه إن المكتبة mysql-connector-java مش موجودة في الـ classpath.

في الحالة دي بنرمي Exception جديد برسالة واضحة للمبرمج.
             */
            throw new RuntimeException("MySQL JDBC driver not found. Please add mysql-connector-java to classpath.", e);
        } catch (SQLException e) {
            /*
            لو حصل أي مشكلة أثناء الاتصال (سيرفر MySQL واقف، أو اسم الـ Database مش موجود، أو الباسورد غلط).

بنرمي Exception برسالة توضح السبب.
             */
            throw new RuntimeException("Failed to connect to database. Please check if MySQL server is running and database 'CafeteriaDB' exists.", e);
        }
    }

    public Connection getConnection() {
        /*
        اللي بيحصل هنا:

لو الـ con (الاتصال بالداتابيز) لسه مش مفتوح (null) أو مقفول (isClosed() = true)، بيرجع ينده على connect() عشان يفتح اتصال جديد.

لو فيه مشكلة وهو بيشيك الحالة، بيمسك الـ SQLException ويرميه كـ RuntimeException برسالة واضحة.

بيرجعلك الـ Connection الجاهز تستعمله.

✅ فايدتها: متخليش عندك Connection ميت، كل مرة تستدعي getConnection() تضمن أنه شغال
         */
        try {
            if (con == null || con.isClosed()) {
                connect();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to check connection status", e);
        }
        return con;
    }

    @Override
    public void close() {
        /*
        اللي بيحصل هنا:

بيشيك لو con مش null ولسه مفتوح (!con.isClosed()).

يقفله عشان يحرر الموارد (resources).

لو حصل خطأ أثناء القفل، بيستخدم الـ logger ويكتب الرسالة على مستوى SEVERE (يعني خطأ مهم).
         */
        try {
            if (con != null && !con.isClosed()) {
                con.close();
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error closing database connection", e);
        }
    }
}
