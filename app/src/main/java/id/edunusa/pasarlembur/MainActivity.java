package id.edunusa.pasarlembur;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Pasar Lembur — tahap awal (fondasi).
 *
 * Beranda katalog contoh yang berjalan offline: pencarian, filter kategori,
 * dan daftar produk contoh dari lima dusun Desa Tanjungsari Timur.
 * Backend produksi (server, akun per pengguna, pembayaran Midtrans, push
 * notification) BELUM ada; pembayaran pada tahap ini hanya COD/simulasi.
 */
public class MainActivity extends Activity {

    private static final int WARNA_HIJAU = Color.rgb(27, 94, 52);
    private static final int WARNA_KREM = Color.rgb(255, 248, 231);
    private static final int WARNA_ORANYE = Color.rgb(230, 126, 34);
    private static final int WARNA_TEKS = Color.rgb(33, 33, 33);
    private static final int WARNA_TEKS_REDUP = Color.rgb(117, 117, 117);

    private static final String[] KATEGORI = {
            "Semua", "Sembako", "Sayur & Buah", "Daging/Ikan/Telur",
            "Makanan Siap Saji", "Kebutuhan Rumah", "Pertanian", "Jasa"
    };

    private final List<Produk> semuaProduk = dataContoh();
    private LinearLayout daftarProduk;
    private TextView infoHasil;
    private String kategoriAktif = "Semua";
    private String kataCari = "";
    private int isiKeranjang = 0;
    private TextView labelKeranjang;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout akar = new LinearLayout(this);
        akar.setOrientation(LinearLayout.VERTICAL);
        akar.setBackgroundColor(WARNA_KREM);

        akar.addView(buatHeader());
        akar.addView(buatPencarian());
        akar.addView(buatBarisKategori());

        infoHasil = new TextView(this);
        infoHasil.setTextColor(WARNA_TEKS_REDUP);
        infoHasil.setTextSize(13);
        infoHasil.setPadding(dp(16), dp(10), dp(16), dp(4));
        akar.addView(infoHasil);

        ScrollView gulir = new ScrollView(this);
        daftarProduk = new LinearLayout(this);
        daftarProduk.setOrientation(LinearLayout.VERTICAL);
        daftarProduk.setPadding(dp(12), dp(4), dp(12), dp(24));
        gulir.addView(daftarProduk);
        akar.addView(gulir, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        setContentView(akar);
        tampilkanProduk();
    }

    private View buatHeader() {
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(16), dp(18), dp(16), dp(10));

        LinearLayout judul = new LinearLayout(this);
        judul.setOrientation(LinearLayout.VERTICAL);

        TextView nama = new TextView(this);
        nama.setText("Pasar Lembur");
        nama.setTextSize(26);
        nama.setTypeface(Typeface.DEFAULT_BOLD);
        nama.setTextColor(WARNA_HIJAU);
        judul.addView(nama);

        TextView sub = new TextView(this);
        sub.setText("Pasar online Desa Tanjungsari Timur, Cikaum, Subang");
        sub.setTextSize(13);
        sub.setTextColor(WARNA_TEKS_REDUP);
        judul.addView(sub);

        header.addView(judul, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        labelKeranjang = new TextView(this);
        labelKeranjang.setText("Keranjang: 0");
        labelKeranjang.setTextSize(14);
        labelKeranjang.setTypeface(Typeface.DEFAULT_BOLD);
        labelKeranjang.setTextColor(Color.WHITE);
        labelKeranjang.setPadding(dp(14), dp(8), dp(14), dp(8));
        labelKeranjang.setBackground(latarBulat(WARNA_ORANYE));
        labelKeranjang.setOnClickListener(v -> Toast.makeText(this,
                isiKeranjang == 0
                        ? "Keranjang masih kosong. Ketuk tombol + Keranjang pada produk."
                        : "Ada " + isiKeranjang + " barang contoh di keranjang. "
                          + "Checkout dan pembayaran online belum aktif pada tahap ini; "
                          + "sementara COD/simulasi.",
                Toast.LENGTH_LONG).show());
        header.addView(labelKeranjang);
        return header;
    }

    private View buatPencarian() {
        EditText cari = new EditText(this);
        cari.setHint("Cari produk atau toko…");
        cari.setSingleLine(true);
        cari.setTextSize(15);
        cari.setPadding(dp(16), dp(12), dp(16), dp(12));
        cari.setBackground(latarBulat(Color.WHITE));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(dp(16), dp(4), dp(16), dp(8));
        cari.setLayoutParams(lp);
        cari.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {
                kataCari = s.toString().trim().toLowerCase(Locale.ROOT);
                tampilkanProduk();
            }
            @Override public void afterTextChanged(Editable s) { }
        });
        return cari;
    }

    private View buatBarisKategori() {
        HorizontalScrollView gulir = new HorizontalScrollView(this);
        gulir.setHorizontalScrollBarEnabled(false);
        LinearLayout baris = new LinearLayout(this);
        baris.setOrientation(LinearLayout.HORIZONTAL);
        baris.setPadding(dp(12), dp(2), dp(12), dp(2));
        for (String kategori : KATEGORI) {
            Button tombol = new Button(this);
            tombol.setText(kategori);
            tombol.setAllCaps(false);
            tombol.setTextSize(13);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.setMargins(dp(4), 0, dp(4), 0);
            tombol.setLayoutParams(lp);
            tombol.setOnClickListener(v -> {
                kategoriAktif = kategori;
                tampilkanProduk();
            });
            baris.addView(tombol);
        }
        gulir.addView(baris);
        return gulir;
    }

    private void tampilkanProduk() {
        daftarProduk.removeAllViews();
        int jumlah = 0;
        for (Produk p : semuaProduk) {
            if (!kategoriAktif.equals("Semua") && !p.kategori.equals(kategoriAktif)) {
                continue;
            }
            if (!kataCari.isEmpty()
                    && !p.nama.toLowerCase(Locale.ROOT).contains(kataCari)
                    && !p.toko.toLowerCase(Locale.ROOT).contains(kataCari)) {
                continue;
            }
            daftarProduk.addView(buatKartu(p));
            jumlah++;
        }
        infoHasil.setText(jumlah + " produk contoh"
                + (kategoriAktif.equals("Semua") ? "" : " · " + kategoriAktif)
                + " · data contoh (DEMO), belum terhubung server");
        if (jumlah == 0) {
            TextView kosong = new TextView(this);
            kosong.setText("Tidak ada produk yang cocok. Coba kata atau kategori lain.");
            kosong.setTextColor(WARNA_TEKS_REDUP);
            kosong.setPadding(dp(8), dp(24), dp(8), dp(24));
            daftarProduk.addView(kosong);
        }
    }

    private View buatKartu(Produk p) {
        LinearLayout kartu = new LinearLayout(this);
        kartu.setOrientation(LinearLayout.VERTICAL);
        kartu.setBackground(latarBulat(Color.WHITE));
        kartu.setPadding(dp(16), dp(14), dp(16), dp(14));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(6), 0, dp(6));
        kartu.setLayoutParams(lp);

        TextView nama = new TextView(this);
        nama.setText(p.nama);
        nama.setTextSize(17);
        nama.setTypeface(Typeface.DEFAULT_BOLD);
        nama.setTextColor(WARNA_TEKS);
        kartu.addView(nama);

        TextView toko = new TextView(this);
        toko.setText(p.toko + " · Dusun " + p.dusun + " · " + p.kategori);
        toko.setTextSize(13);
        toko.setTextColor(WARNA_TEKS_REDUP);
        kartu.addView(toko);

        LinearLayout barisBawah = new LinearLayout(this);
        barisBawah.setOrientation(LinearLayout.HORIZONTAL);
        barisBawah.setGravity(Gravity.CENTER_VERTICAL);
        barisBawah.setPadding(0, dp(8), 0, 0);

        TextView harga = new TextView(this);
        harga.setText(rupiah(p.harga) + " / " + p.satuan);
        harga.setTextSize(16);
        harga.setTypeface(Typeface.DEFAULT_BOLD);
        harga.setTextColor(WARNA_HIJAU);
        barisBawah.addView(harga, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        Button tambah = new Button(this);
        tambah.setText("+ Keranjang");
        tambah.setAllCaps(false);
        tambah.setOnClickListener(v -> {
            isiKeranjang++;
            labelKeranjang.setText("Keranjang: " + isiKeranjang);
            Toast.makeText(this, p.nama + " masuk keranjang contoh.",
                    Toast.LENGTH_SHORT).show();
        });
        barisBawah.addView(tambah);
        kartu.addView(barisBawah);

        kartu.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle(p.nama)
                .setMessage(p.deskripsi + "\n\n"
                        + "Toko: " + p.toko + " (Dusun " + p.dusun + ")\n"
                        + "Harga: " + rupiah(p.harga) + " / " + p.satuan + "\n\n"
                        + "Catatan: ini data contoh tahap awal. Pesanan, pembayaran "
                        + "online, dan chat penjual aktif setelah server produksi siap; "
                        + "sementara COD/simulasi.")
                .setPositiveButton("Tutup", null)
                .show());
        return kartu;
    }

    private GradientDrawable latarBulat(int warna) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(warna);
        d.setCornerRadius(dp(14));
        return d;
    }

    private int dp(int nilai) {
        return Math.round(nilai * getResources().getDisplayMetrics().density);
    }

    private String rupiah(long nilai) {
        NumberFormat f = NumberFormat.getInstance(new Locale("in", "ID"));
        return "Rp" + f.format(nilai);
    }

    private static List<Produk> dataContoh() {
        List<Produk> daftar = new ArrayList<>();
        daftar.add(new Produk("Beras Premium 5 kg", "Warung Bu Teti", "Krajan 1",
                "Sembako", 72000, "karung",
                "Beras pulen hasil panen warga, dikemas 5 kg."));
        daftar.add(new Produk("Gas LPG 3 kg", "Warung Bu Teti", "Krajan 1",
                "Kebutuhan Rumah", 22000, "tabung",
                "Gas melon 3 kg, tukar tabung kosong."));
        daftar.add(new Produk("Sayur Bayam Segar", "Kebun Pak Dedi", "Krajan 2",
                "Sayur & Buah", 5000, "ikat",
                "Bayam dipetik pagi hari dari kebun sendiri."));
        daftar.add(new Produk("Cabai Rawit Merah", "Kebun Pak Dedi", "Krajan 2",
                "Sayur & Buah", 38000, "kg",
                "Cabai rawit segar, bisa beli seperempat kilo."));
        daftar.add(new Produk("Telur Ayam Kampung", "Peternakan Bu Sari", "Lampeni",
                "Daging/Ikan/Telur", 28000, "kg",
                "Telur ayam kampung dari kandang rumahan."));
        daftar.add(new Produk("Ikan Lele Segar", "Kolam Pak Ujang", "Lampeni",
                "Daging/Ikan/Telur", 24000, "kg",
                "Lele hidup dari kolam, dibersihkan bila diminta."));
        daftar.add(new Produk("Nasi Goreng Toping Tempe", "Dapur Bu Entin", "Turi",
                "Makanan Siap Saji", 12000, "porsi",
                "Nasi goreng rumahan dengan toping tempe bumbu kecap manis-gurih "
                        + "dan jeruk limo. Dibuat saat dipesan."));
        daftar.add(new Produk("Nasi Rames Ayam Goreng", "Dapur Bu Entin", "Turi",
                "Makanan Siap Saji", 15000, "porsi",
                "Nasi rames lengkap dengan ayam goreng dan sambal."));
        daftar.add(new Produk("Es Teh Manis Jumbo", "Kedai Teh Neng Rina", "Kurutug",
                "Makanan Siap Saji", 5000, "gelas",
                "Es teh manis gelas jumbo, biang teh diseduh tiap pagi."));
        daftar.add(new Produk("Pupuk Organik Kompos", "Kelompok Tani Mekar", "Kurutug",
                "Pertanian", 35000, "karung",
                "Kompos matang dari kotoran ternak dan sisa tanaman."));
        daftar.add(new Produk("Benih Padi Unggul", "Kelompok Tani Mekar", "Kurutug",
                "Pertanian", 65000, "kg",
                "Benih padi bersertifikat untuk musim tanam berikutnya."));
        daftar.add(new Produk("Jasa Servis Motor Panggilan", "Bengkel Kang Asep", "Krajan 1",
                "Jasa", 50000, "kunjungan",
                "Servis ringan dan ganti oli di rumah, area desa."));
        return daftar;
    }

    private static final class Produk {
        final String nama;
        final String toko;
        final String dusun;
        final String kategori;
        final long harga;
        final String satuan;
        final String deskripsi;

        Produk(String nama, String toko, String dusun, String kategori,
               long harga, String satuan, String deskripsi) {
            this.nama = nama;
            this.toko = toko;
            this.dusun = dusun;
            this.kategori = kategori;
            this.harga = harga;
            this.satuan = satuan;
            this.deskripsi = deskripsi;
        }
    }
}
