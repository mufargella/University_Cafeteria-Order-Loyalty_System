package DB;

import Core.Admin;
import Services.PasswordHasher;

import java.sql.*;
import java.util.logging.Logger;
import java.util.logging.Level;

public class AdminDAO {
    private static final Logger logger = Logger.getLogger(AdminDAO.class.getName());
    //خد اسم الكلاس (AdminDAO) كـ "tag" في اللوجات → بحيث لو طلع Error تعرف جاي من أنهي كلاس.
    /*
    Logger يعني إيه؟

الـ Logger في جافا هو أداة بتساعدك تعمل logging (يعني تطلع رسائل في الـ console أو ملف log) بدل ما تستخدم System.out.println.

تقدر تسجل:

معلومات (info)

تحذيرات (warning)

أخطاء (severe / error)

أو رسائل للتجريب (debug / fine)
     */
    private final Connection conn;
    //هنا بيعمل متغير Connection (الاتصال بالداتابيز).
    //
    //final يعني لازم يتعمله initialization في الـ constructor ومش هيتغير بعد كده (هتفضل ماسك نفس الـ connection طول عمر الـ object).

    public AdminDAO() {
        DBconnection db = new DBconnection();
        //ده بيروح يفتح connection مع قاعدة البيانات (لأن DBconnection جوة constructor بتاعه بينادي على connect()).
        this.conn = db.getConnection();
        //بيجيب الـ Connection من كائن DBconnection ويحطه في المتغير conn (اللي هو final).
    }

    public AdminDAO(Connection connection) {
        this.conn = connection;
        //السطر ده بيخلي الكلاس يستخدم الـ connection اللي اتبعتله بدل ما يعمل connection جديد.
    }

    public void save(Admin admin) {
        String sql = "INSERT INTO admins (username, password_hash, name, role) VALUES (?, ?, ?, ?)";
        /*
        دي جملة SQL لإضافة Admin جديد في جدول admins.

الـ ? placeholders هيتملوا بعدين بالبيانات من الـ admin.
         */
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            /*
            PreparedStatement بيستخدم بدل الـ Statement العادي لأنه:

آمن ضد SQL Injection.

بيسمح بإعادة استخدام الاستعلام.

Statement.RETURN_GENERATED_KEYS معناه إننا عايزين الـ ID الجديد اللي الـ database هيولده (مثلاً auto_increment id).
             */
            //هنا بيملى الـ ? بالبيانات اللي جايه من object admin.
            ps.setString(1, admin.getUsername());
            ps.setString(2, admin.getPasswordHash());
            ps.setString(3, admin.getName());
            ps.setString(4, admin.getRole());

            ps.executeUpdate();
            /*
            ده بينفذ جملة SQL (INSERT).

بيرجع عدد الصفوف اللي اتأثرت
             */
//استخراج الـ Generated Key (ID الجديد)
            try (ResultSet rs = ps.getGeneratedKeys()) {
                /*
                بعد ما الإدخال ينجح، نجيب الـ ID اللي اتولد أوتوماتيك (auto-increment).

لو لقي ID، بنخزنه جوا object admin باستخدام setId.

كده الـ object اللي في الذاكرة بقى متزامن مع الـ database.
                 */
                if (rs.next()) {
                    admin.setId(rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            /*
            لو حصل خطأ في الـ SQL أو الاتصال، بيتسجل في الـ log.

Level.SEVERE = خطأ خطير محتاج متابعة.
             */
            logger.log(Level.SEVERE, "Error saving admin: " + admin.getUsername(), e);
        }
    }

    public Admin findByUsername(String username) {
        String sql = "SELECT id, username, password_hash, name, role FROM admins WHERE username = ?";
        //هنا بنقول للـ DB:
        //هات الأعمدة id, username, password_hash, name, role من جدول admins بشرط إن username = القيمة اللي هنبعتها.
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            /*
            conn 👉 ده الـ Connection مع قاعدة البيانات (اللي أخدناه من DBconnection).

prepareStatement(sql) 👉 بيجهز الاستعلام sql اللي كتبناه:
             */
            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {
                /*
                ps.executeQuery() 👉 بينفذ الاستعلام اللي حضرناه (بـ PreparedStatement).

بيرجع نتيجة الاستعلام على شكل ResultSet (rs).

try (...) { } دي اسمها try-with-resources → معناها إن rs هيتقفل أوتوماتيك بعد ما نخلص (من غير ما نكتب rs.close()).
                 */
                if (rs.next()) {
                    /*
                    rs.next() بتنقل المؤشر على أول صف في النتيجة (لو فيه بيانات).

لو فيه صف واحد (يعني لقى admin بالـ username)، الشرط هيبقى true.

لو مفيش، هيتخطى ويرجع null.
                     */

                    Admin admin = new Admin();
                    /*
                    نا بناخد القيم من الـ ResultSet (rs) ونحطها في object الـ admin.

rs.getInt("id")  يجيب العمود "id" كـ int.

rs.getString("username")  يجيب العمود "username" كـ String.
وهكذا مع باقي الأعمدة.
                     */
                    admin.setId(rs.getInt("id"));
                    admin.setUsername(rs.getString("username"));
                    admin.setPasswordHash(rs.getString("password_hash"));
                    admin.setName(rs.getString("name"));
                    admin.setRole(rs.getString("role"));
                    return admin;
                }
            }
        } catch (SQLException e) {
            /*
            لو حصل خطأ في SQL، بنسجله في الـ logger.

ولو مفيش نتيجة، الـ method بترجع null
             */
            logger.log(Level.SEVERE, "Error finding admin: " + username, e);
        }
        return null;
    }

    public boolean adminExists() {
        String sql = "SELECT COUNT(*) FROM admins";
        /*
        COUNT(*) بيعد كل الصفوف اللي في جدول admins.

يعني بيرجع رقم (0 لو الجدول فاضي، أو >0 لو فيه صفوف).
         */
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            /*

حضرنا PreparedStatement من الـ connection.

ونفذنا الاستعلام بـ executeQuery()، وده بيرجع ResultSet (اللي فيه النتيجة).

استخدمنا try-with-resources علشان ps و rs يتقفلوا أوتوماتيك بعد الاستخدام.


             */
            if (rs.next()) {
                /*
                rs.next() بتحرك المؤشر لأول صف من النتيجة.

في حالتنا النتيجة صف واحد بس، فيه قيمة العد (COUNT(*)).

rs.getInt(1) يعني هات العمود الأول (العد).

لو العد > 0 → فيه Admins → ترجع true.

لو = 0 → مفيش Admins → ترجع false.
                 */
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            /*
            لو حصل SQLException، بيسجله في الـ logger.

وبيرجع false كـ fallback (يعني يعتبر مفيش Admin).
             */
            logger.log(Level.SEVERE, "Error checking if admin exists", e);
        }
        return false;
    }

    public void createDefaultAdmin() {
        Admin defaultAdmin = new Admin("admin", "admin123", "System Administrator", "ADMIN");
        save(defaultAdmin);
        /*
        هنا استدعينا الميثود save() اللي انت كاتبها قبل كده.

دي اللي بتعمل INSERT جوه قاعدة البيانات وتخزن ال admin.
         */
    }
}
