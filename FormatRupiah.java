import java.text.NumberFormat;
import java.util.Locale;

public class FormatRupiah {

    public static String format(long jumlah) {
        NumberFormat formatAngka = NumberFormat.getIntegerInstance(new Locale("id", "ID"));
        formatAngka.setGroupingUsed(true);
        return formatAngka.format(jumlah);
    }
}
