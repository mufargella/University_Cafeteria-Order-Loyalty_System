package Values;

import Enums.Currency;

import java.math.BigDecimal;

public class Money {
    private BigDecimal amount;
    /*
    هنا بتخزن القيمة المالية (المبلغ).

استخدمنا BigDecimal بدل double عشان الأرقام العشرية في الفلوس لازم تكون دقيقة جدًا (الـ double بيعمل rounding errors).
     */
    private Currency currency; //  String

    public Money(double amount, Currency currency) {
        this.amount = BigDecimal.valueOf(amount);
        this.currency = currency;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public Currency getCurrency() {
        return currency;
    }

    public Money add(Money other) {
        if (other == null) {
            /*
            بيتأكد إنك مش بتمرر null بدل Money تاني.

لو حصل كده → يرمي IllegalArgumentException
             */
            throw new IllegalArgumentException("Cannot add null money");
        }
        if (!this.currency.equals(other.currency)) {
            //this.currency != other.currency
            //!this.currency.equals(other.currency)

            /*
            if (this.currency != other.currency)

بيتأكد إن العملتين متطابقين.

مش منطقي تجمع 100 USD + 200 EGP من غير ما تعمل تحويل.

لو مختلفين → يرمي exception.
             */
            throw new IllegalArgumentException("Currencies must match to add: " + this.currency + " vs " + other.currency);
        }
        return new Money(this.amount.add(other.amount).doubleValue(), this.currency);
        /*
        this.amount.add(other.amount)

هنا بيستخدم BigDecimal.add() عشان يجمع المبلغين.

النتيجة بتكون BigDecimal.
         */
    }

    public Money subtract(Money other) {
        if (other == null) {
            throw new IllegalArgumentException("Cannot subtract null money");
        }
        if (!this.currency.equals(other.currency)) {
            throw new IllegalArgumentException("Currencies must match to subtract: " + this.currency + " vs " + other.currency);
        }
        BigDecimal result = this.amount.subtract(other.amount);
        //بيطرح المبالغ باستخدام BigDecimal (كويس جدًا عشان الدقة).
        if (result.compareTo(BigDecimal.ZERO) < 0) {
            /*
            بيتأكد إن النتيجة مش سالبة.

compareTo بيرجع:

-1 لو أقل

0 لو مساوي

1 لو أكبر

فـ الشرط ده معناه: لو النتيجة سالبة → ارمي Exception.
             */
            throw new IllegalArgumentException("Result cannot be negative");
        }
        return new Money(result.doubleValue(), this.currency);
    }

    public Money multiply(int factor) {
        if (factor < 0) {
            //بتحقق إن المعامل (factor) مش سالب، لأن مش منطقي تضرب فلوس في عدد سالب.
            throw new IllegalArgumentException("Factor cannot be negative");
        }
        return new Money(this.amount.multiply(BigDecimal.valueOf(factor)).doubleValue(), this.currency);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true; //تحقق سريع: لو الاتنين نفس الكائن → يرجع true مباشرة.
        if (obj == null || getClass() != obj.getClass()) return false;//لو obj = null أو نوعه مختلف → مش متساوي.
        Money money = (Money) obj;
        return amount.compareTo(money.amount) == 0 && currency.equals(money.currency);
        /*
        amount.compareTo(money.amount) == 0
بيقارن قيم الـ BigDecimal وبيتعامل إن 100.0 = 100.00 = 100، وده أدق من equals() بتاع BigDecimal اللي ممكن يعتبرهم مختلفين لو scale مختلف.
        نا بتقارن القيم الحقيقية للعملة (زي "USD" أو "EUR") مش مكانها في الذاكرة.
لو كنت سيبتها == كان ممكن ترجع false حتى لو العملة هي نفسها لأن == بيقارن العنوان في الذاكرة مش القيمة.
         */

        // return amount.compareTo(money.amount) == 0 && currency == money.currency;
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(amount, currency);
        /*
        انت بتستخدم Objects.hash(amount, currency)، وده بيرجع رقم (int) متولّد من قيمة amount و currency.

وبالتالي لو اتنين Money عندهم نفس المبلغ ونفس العملة → نفس الـ hashCode.

ولو مختلفين → غالبًا هيطلعوا مختلفين.
         */
    }

    @Override
    public String toString() {
        return amount + " " + currency;
    }
}
