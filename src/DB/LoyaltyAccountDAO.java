package DB;

import Core.LoyaltyAccount;
import Interfaces.ILoyaltyAccount;

import java.sql.*;
import java.util.logging.Logger;
import java.util.logging.Level;

public class LoyaltyAccountDAO implements ILoyaltyAccount {
    private static final Logger logger = Logger.getLogger(LoyaltyAccountDAO.class.getName());
    /*
    Logger:
ده من مكتبة الـ Java Util Logging (java.util.logging.Logger).
وظيفته يسجّل أي رسائل أو Errors أو Warnings تحصل جوه الكلاس.

Logger.getLogger(...):
بيرجعلك Object من نوع Logger.

LoyaltyAccountDAO.class.getName():
ده بيرجع اسم الكلاس "LoyaltyAccountDAO" كـ String.
الهدف منه إن الـ Logs اللي بتتكتب تبقى واضحة جاية منين (من أي Class)
     */
    private final Connection conn;
    /*
    n:
ده من JDBC (java.sql.Connection)، بيمثل الاتصال بقاعدة البيانات.

final:
معناها إنك لازم تدي قيمة للمتغير ده (عادة في الـ constructor)، وبعدها مش هتقدر تغيّر الـ reference بتاعه.
(لكن تقدر تستخدمه وتبعت Queries وتعمل عمليات بيه عادي).

private:
     */

    public LoyaltyAccountDAO() {
        DBconnection db = new DBconnection();
        /*
        لكلاس ده مسؤول عن إعداد الاتصال بالـ Database (يعني فيه كود بيجهّز الـ Driver، URL، username, password).
         */
        this.conn = db.getConnection();
        /*
        db.getConnection()

هنا بتنده على ميثود اسمها getConnection() من الكائن db اللي معمول من الكلاس DBconnection.

الميثود دي بترجع كائن من نوع Connection (جاي من مكتبة JDBC).

الكائن Connection ده هو "الوصلة" اللي Java بيستخدمها علشان يتكلم مع قاعدة البيانات (MySQL
         */
    }

    // Constructor for dependency injection
    public LoyaltyAccountDAO(Connection connection) {
        /*
        الكونستركتور ده بيستقبل كائن Connection جاهز (واحد من برّه الكلاس).

بدل ما الكلاس هو اللي يروح يعمل new DBconnection() ويجيب الكونكشن بنفسه، هو بياخد الكونكشن كـ dependency injection.

بعد كده بيخزن الكونكشن اللي جاي في الـ field conn الخاص بالكائن
         */
        this.conn = connection;
    }

    public int save(LoyaltyAccount account) {
        String sql = "INSERT INTO loyalty_accounts(points) VALUES(?)";
        /*
        هنا بنكتب جملة SQL لإضافة صف جديد في جدول loyalty_accounts.

إحنا بنخزن بس قيمة الـ points (النقاط).

العمود id غالبًا Auto Increment، عشان كده مش مذكور في الـ INSERT.
         */
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            /*
            حضّر جملة SQL عشان تتنفذ.

وارجعلي أي مفاتيح (keys) اتولدت أوتوماتيك بعد الإدخال (زي الـ id)
             */
            ps.setInt(1, account.getPoints());
            /*
            هنا بنحط قيمة الـ points اللي جاي من الكائن account.

? اللي في SQL هتتاخد مكانها القيمة دي.
             */
            ps.executeUpdate();
            /*
            بينفذ الـ INSERT في قاعدة البيانات.

بيرجع عدد الصفوف المتأثرة (هنا هيبقى دايمًا 1 طالما العملية نجحت).
             */

            try (ResultSet rs = ps.getGeneratedKeys()) {
                /*
                ps.getGeneratedKeys() بترجع الـ IDs اللي اتولدت أوتوماتيك.

rs.next() عشان نتحرك لأول نتيجة.

rs.getInt(1) بترجع قيمة العمود الأول (الـ id).

account.setId(id) بيخزن الـ id ده جوا الكائن نفسه.

وبعدين بيرجع الـ id للـ caller.
                 */
                if (rs.next()) {
                    int id = rs.getInt(1);
                    account.setId(id); // set id in the object
                    return id;
                }
            }
        } catch (SQLException e) {
            /*
            لو حصل خطأ (زي مشكلة في SQL أو DB مش شغالة)، الكود هيمسك الـ Exception.

يكتب في الـ log رسالة بالخطأ.

ويرجع 0 كإشارة إن العملية فشلت.
             */
            logger.log(Level.SEVERE, "Error saving loyalty account", e);
        }
        return 0;
    }

    /*
    الكود ده بيعمل تحديث (Update) لصف موجود في جدول loyalty_accounts باستخدام id، وبيعدل فيه عدد النقاط points.
     */
    @Override
    public void update(LoyaltyAccount account) {
        String sql = "UPDATE loyalty_accounts SET points=? WHERE id=?";
        /*
        جملة SQL عادية بتقول:

حدّث جدول loyalty_accounts.

غيّر العمود points لقيمة جديدة.

لكن بس للصف اللي id بتاعه يساوي قيمة معينة.
         */
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            /*
            conn

ده هو الـ Connection اللي ماسك الاتصال بقاعدة البيانات.

يعني من غيره مش هتعرف تعمل Queries أو Updates.

conn.prepareStatement(sql)

هنا بنقول للـ Connection: "جهّزلي أمر SQL قابل للتنفيذ".

الأمر (الـ SQL statement) موجود في المتغير sql (مثلاً: "UPDATE loyalty_accounts SET points=? WHERE id=?").

كلمة "prepare" معناها إن قاعدة البيانات بتحلّل الأمر (SQL statement) مرة واحدة وتجهزه للتنفيذ بأمان.

PreparedStatement

ده Object بيتبني من جملة SQL اللي كتبناها.

بيسمحلك تحط القيم بدل ? باستخدام ps.setInt(...) أو ps.setString(...) وهكذا.

بيمنع SQL Injection، لأن القيم بتتبعت منفصلة عن نص الاستعلام.

ps

ده المتغير اللي بيمثل الـ PreparedStatement نفسه.

من خلاله هتقدر:

تحط القيم (بـ setInt / setString ...).

تنفذ الاستعلام (executeQuery أو executeUpdate).
             */
            ps.setInt(1, account.getPoints());
            ps.setInt(2, account.getId());
            /*
            ps.setInt(1, ...): بتحط قيمة الـ points الجديدة مكان أول ?.

ps.setInt(2, ...): بتحط قيمة الـ id مكان تاني ?.

يعني بنقول: "عدّل الصف اللي id = كذا، وخلي points = كذا".
             */
            ps.executeUpdate();
            /*
            دي بتنفذ جملة الـ UPDATE في قاعدة البيانات.

مش بترجع حاجة، لكن بتأثر على الصف اللي ليه نفس الـ id.
             */
        } catch (SQLException e) {
            /*
            لو حصل خطأ (مثلاً مفيش اتصال بقاعدة البيانات، أو id مش موجود)، الكود هيسجّل الخطأ في الـ log.

Level.SEVERE معناها إن الخطأ خطير.
             */
            logger.log(Level.SEVERE, "Error updating loyalty account with id: " + account.getId(), e);
        }
    }

    @Override
    public LoyaltyAccount findById(int id) {
        String sql = "SELECT id, points FROM loyalty_accounts WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            /*
            هنا جهّزنا الـ PreparedStatement بناءً على الاستعلام.

استخدمنا try-with-resources عشان الـ ps يتقفل أوتوماتيك بعد ما نخلص (حتى لو حصل خطأ).
             */
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                /*
                نفذنا الاستعلام باستخدام executeQuery() (لأنه SELECT).

الناتج بيتخزن في حاجة اسمها ResultSet (دي بترجع كل الصفوف اللي الاستعلام لقاها).

برضه مستخدمين try-with-resources عشان الـ rs يتقفل لوحده.
                 */
                if (rs.next()) {
                    /*
                    rs.next() بيحرك المؤشر على الصف الأول لو موجود.

لو مفيش صف بيرجع false.
                     */
                    /*
                    لو لقينا صف:

عملنا object جديد من LoyaltyAccount.

خدنا العمود id والعمود points من قاعدة البيانات، وحطيناهم في الكائن.

رجعنا الكائن اللي يمثل الصف ده.
                     */
                    LoyaltyAccount acc = new LoyaltyAccount();
                    acc.setId(rs.getInt("id"));
                    acc.setPoints(rs.getInt("points"));
                    return acc;
                }
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error finding loyalty account with id: " + id, e);
            //لو حصلت مشكلة (زي إن الاستعلام فشل أو الاتصال مقطوع)، بيتسجل خطأ في الـ logger.
        }
        return null; //لو مفيش نتيجة (الصف مش موجود) أو حصل خطأ → الميثود هترجع null.
    }

    @Override
    public void delete(int id) {
        //الهدف: تحذف الصف اللي ليه نفس الـ id من جدول loyalty_accounts.
        String sql = "DELETE FROM loyalty_accounts WHERE id=?";
        /*
        "امسح من جدول loyalty_accounts الصف اللي العمود id فيه يساوي القيمة اللي هنعينها بعدين".

? دي Placeholder هنحط مكانها الـ id.
         */
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            /*
            حضرنا PreparedStatement بالاستعلام.

برضه مستخدمين try-with-resources عشان الـ ps يتقفل أوتوماتيك بعد الاستخدام.
             */
            ps.setInt(1, id);
            /*
            ربطنا أول ? في الاستعلام بالقيمة اللي جايالي في الباراميتر id.

لو id = 3 → الاستعلام هيبقى:
"DELETE FROM loyalty_accounts WHERE id=3"
             */
            ps.executeUpdate();
            /*
            فذنا الاستعلام.

executeUpdate() بتستخدم مع INSERT / UPDATE / DELETE لأنها بترجع عدد الصفوف المتأثرة.

هنا مش محتاجين الرقم اللي بيرجعه، فا اكتفينا بتنفيذ الحذف.
             */
        } catch (SQLException e) {
            /*
            لو حصل خطأ (زي إن الـ id مش موجود، أو مشكلة في الاتصال بالداتابيز) → بيتسجل في الـ logger.
             */
            logger.log(Level.SEVERE, "Error deleting loyalty account with id: " + id, e);
        }
    }
}
