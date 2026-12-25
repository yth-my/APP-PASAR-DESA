package id.edunusa.pasarlembur;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Pasar Lembur v1.1 — tampilan e-commerce ringan, offline.
 *
 * Beranda katalog contoh: header hijau, pita info desa, pencarian dengan
 * tombol filter kategori di sampingnya, kartu produk 2 kolom dengan ilustrasi produk yang digambar
 * programatis (tanpa file gambar biner, tanpa foto berhak cipta), halaman
 * keranjang sederhana, dan halaman akun contoh.
 *
 * Backend produksi (server, akun per pengguna, pembayaran Midtrans, push)
 * BELUM ada; pembayaran sementara COD/simulasi dan data berlabel DEMO.
 */
public class MainActivity extends Activity {

    private static final int HIJAU = Color.rgb(27, 94, 52);
    private static final int HIJAU_GELAP = Color.rgb(18, 66, 37);
    private static final int HIJAU_MUDA = Color.rgb(220, 240, 224);
    private static final int KREM = Color.rgb(255, 248, 231);
    private static final int ORANYE = Color.rgb(230, 126, 34);
    private static final int MERAH = Color.rgb(198, 40, 40);
    private static final int TEKS = Color.rgb(33, 33, 33);
    private static final int REDUP = Color.rgb(117, 117, 117);
    private static final int GARIS = Color.rgb(224, 216, 196);

    private static final String[] KATEGORI = {
            "Semua", "Sembako", "Sayur & Buah", "Daging/Ikan/Telur",
            "Makanan Siap Saji", "Kebutuhan Rumah", "Pertanian", "Jasa"
    };

    private final List<Produk> semuaProduk = dataContoh();
    private final Map<Produk, Integer> keranjang = new LinkedHashMap<>();

    private LinearLayout daftarProduk;
    private TextView tombolFilter;
    private LinearLayout isiKeranjangView;
    private TextView infoHasil;
    private TextView labelKeranjangHeader;
    private TextView navBeranda;
    private TextView navKeranjang;
    private TextView navAkun;
    private View halamanBeranda;
    private View halamanKeranjang;
    private View halamanAkun;
    private String kategoriAktif = "Semua";
    private String kataCari = "";
    private int halamanAktif = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout akar = new LinearLayout(this);
        akar.setOrientation(LinearLayout.VERTICAL);
        akar.setBackgroundColor(KREM);

        akar.addView(buatHeader());

        FrameLayout wadah = new FrameLayout(this);
        halamanBeranda = buatHalamanBeranda();
        halamanKeranjang = buatHalamanKeranjang();
        halamanAkun = buatHalamanAkun();
        wadah.addView(halamanBeranda);
        wadah.addView(halamanKeranjang);
        wadah.addView(halamanAkun);
        akar.addView(wadah, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        akar.addView(buatNavigasiBawah());
        setContentView(akar);
        pindahHalaman(0);
        tampilkanProduk();
    }

    @Override
    public void onBackPressed() {
        if (halamanAktif != 0) {
            pindahHalaman(0);
        } else {
            super.onBackPressed();
        }
    }

    // ---------- Header & navigasi ----------

    private View buatHeader() {
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(16), dp(16), dp(16), dp(14));
        GradientDrawable latar = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{HIJAU_GELAP, HIJAU});
        header.setBackground(latar);

        LinearLayout judul = new LinearLayout(this);
        judul.setOrientation(LinearLayout.VERTICAL);
        TextView nama = teks("Pasar Lembur", 25, true, Color.WHITE);
        judul.addView(nama);
        judul.addView(teks("Pasar online Desa Tanjungsari Timur · Cikaum, Subang",
                12, false, Color.rgb(205, 232, 213)));
        header.addView(judul, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        labelKeranjangHeader = teks("Keranjang: 0", 13, true, Color.WHITE);
        labelKeranjangHeader.setPadding(dp(12), dp(8), dp(12), dp(8));
        labelKeranjangHeader.setBackground(latarBulat(ORANYE, 20));
        labelKeranjangHeader.setOnClickListener(v -> pindahHalaman(1));
        header.addView(labelKeranjangHeader);
        return header;
    }

    private View buatNavigasiBawah() {
        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setBackgroundColor(Color.WHITE);
        nav.setPadding(dp(8), dp(6), dp(8), dp(10));
        navBeranda = tombolNav("Beranda", 0);
        navKeranjang = tombolNav("Keranjang", 1);
        navAkun = tombolNav("Akun", 2);
        nav.addView(navBeranda, bobot());
        nav.addView(navKeranjang, bobot());
        nav.addView(navAkun, bobot());
        return nav;
    }

    private TextView tombolNav(String label, int halaman) {
        TextView t = teks(label, 14, true, REDUP);
        t.setGravity(Gravity.CENTER);
        t.setPadding(dp(6), dp(10), dp(6), dp(10));
        t.setOnClickListener(v -> pindahHalaman(halaman));
        return t;
    }

    private void pindahHalaman(int halaman) {
        halamanAktif = halaman;
        halamanBeranda.setVisibility(halaman == 0 ? View.VISIBLE : View.GONE);
        halamanKeranjang.setVisibility(halaman == 1 ? View.VISIBLE : View.GONE);
        halamanAkun.setVisibility(halaman == 2 ? View.VISIBLE : View.GONE);
        gayaNav(navBeranda, halaman == 0);
        gayaNav(navKeranjang, halaman == 1);
        gayaNav(navAkun, halaman == 2);
        if (halaman == 1) {
            tampilkanKeranjang();
        }
    }

    private void gayaNav(TextView t, boolean aktif) {
        t.setTextColor(aktif ? Color.WHITE : REDUP);
        t.setBackground(aktif ? latarBulat(HIJAU, 18) : null);
    }

    // ---------- Halaman beranda ----------

    private View buatHalamanBeranda() {
        LinearLayout kolom = new LinearLayout(this);
        kolom.setOrientation(LinearLayout.VERTICAL);

        ScrollView gulir = new ScrollView(this);
        LinearLayout isi = new LinearLayout(this);
        isi.setOrientation(LinearLayout.VERTICAL);
        isi.setPadding(0, dp(10), 0, dp(20));

        isi.addView(buatPitaInfo());
        isi.addView(buatPencarian());

        infoHasil = teks("", 12, false, REDUP);
        infoHasil.setPadding(dp(16), dp(8), dp(16), dp(2));
        isi.addView(infoHasil);

        daftarProduk = new LinearLayout(this);
        daftarProduk.setOrientation(LinearLayout.VERTICAL);
        daftarProduk.setPadding(dp(10), dp(2), dp(10), 0);
        isi.addView(daftarProduk);

        gulir.addView(isi);
        kolom.addView(gulir, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        return kolom;
    }

    private View buatPitaInfo() {
        TextView pita = teks("Info Desa: belanja dari tetangga sendiri, "
                + "uang berputar di kampung. Promo contoh: Es Teh Jumbo & "
                + "Nasi Rames lagi diskon!", 13, false, Color.rgb(94, 58, 0));
        pita.setPadding(dp(14), dp(10), dp(14), dp(10));
        pita.setBackground(latarBulat(Color.rgb(255, 236, 179), 14));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(dp(16), 0, dp(16), dp(10));
        pita.setLayoutParams(lp);
        return pita;
    }

    private View buatPencarian() {
        LinearLayout baris = new LinearLayout(this);
        baris.setOrientation(LinearLayout.HORIZONTAL);
        baris.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams lpBaris = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lpBaris.setMargins(dp(16), 0, dp(16), dp(10));
        baris.setLayoutParams(lpBaris);

        EditText cari = new EditText(this);
        cari.setHint("Cari produk atau toko…");
        cari.setSingleLine(true);
        cari.setTextSize(15);
        cari.setPadding(dp(16), dp(12), dp(16), dp(12));
        GradientDrawable latar = latarBulat(Color.WHITE, 24);
        latar.setStroke(dp(1), GARIS);
        cari.setBackground(latar);
        cari.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {
                kataCari = s.toString().trim().toLowerCase(Locale.ROOT);
                tampilkanProduk();
            }
            @Override public void afterTextChanged(Editable s) { }
        });
        baris.addView(cari, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        tombolFilter = teks(kategoriAktif + " \u25BE", 14, true, HIJAU);
        tombolFilter.setGravity(Gravity.CENTER);
        tombolFilter.setSingleLine(true);
        tombolFilter.setEllipsize(TextUtils.TruncateAt.END);
        tombolFilter.setPadding(dp(14), dp(13), dp(14), dp(13));
        GradientDrawable latarFilter = latarBulat(Color.WHITE, 24);
        latarFilter.setStroke(dp(1), HIJAU);
        tombolFilter.setBackground(latarFilter);
        tombolFilter.setContentDescription("Filter kategori");
        LinearLayout.LayoutParams lpFilter = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lpFilter.setMargins(dp(8), 0, 0, 0);
        tombolFilter.setLayoutParams(lpFilter);
        tombolFilter.setOnClickListener(v -> pilihKategori());
        baris.addView(tombolFilter);
        return baris;
    }

    private void pilihKategori() {
        int terpilih = 0;
        for (int i = 0; i < KATEGORI.length; i++) {
            if (KATEGORI[i].equals(kategoriAktif)) {
                terpilih = i;
                break;
            }
        }
        new AlertDialog.Builder(this)
                .setTitle("Filter kategori")
                .setSingleChoiceItems(KATEGORI, terpilih, (dialog, which) -> {
                    kategoriAktif = KATEGORI[which];
                    tombolFilter.setText(kategoriAktif + " \u25BE");
                    tampilkanProduk();
                    dialog.dismiss();
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void tampilkanProduk() {
        daftarProduk.removeAllViews();
        List<Produk> hasil = new ArrayList<>();
        for (Produk p : semuaProduk) {
            if (!kategoriAktif.equals("Semua") && !p.kategori.equals(kategoriAktif)) {
                continue;
            }
            if (!kataCari.isEmpty()
                    && !p.nama.toLowerCase(Locale.ROOT).contains(kataCari)
                    && !p.toko.toLowerCase(Locale.ROOT).contains(kataCari)) {
                continue;
            }
            hasil.add(p);
        }
        infoHasil.setText(hasil.size() + " produk contoh"
                + (kategoriAktif.equals("Semua") ? "" : " · " + kategoriAktif)
                + " · data contoh (DEMO), belum terhubung server");
        if (hasil.isEmpty()) {
            TextView kosong = teks(
                    "Tidak ada produk yang cocok. Coba kata atau kategori lain.",
                    14, false, REDUP);
            kosong.setPadding(dp(8), dp(24), dp(8), dp(24));
            daftarProduk.addView(kosong);
            return;
        }
        for (int i = 0; i < hasil.size(); i += 2) {
            LinearLayout baris = new LinearLayout(this);
            baris.setOrientation(LinearLayout.HORIZONTAL);
            baris.addView(buatKartu(hasil.get(i)), bobotKartu());
            if (i + 1 < hasil.size()) {
                baris.addView(buatKartu(hasil.get(i + 1)), bobotKartu());
            } else {
                View pengisi = new View(this);
                baris.addView(pengisi, bobotKartu());
            }
            daftarProduk.addView(baris);
        }
    }

    private LinearLayout.LayoutParams bobotKartu() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        lp.setMargins(dp(5), dp(5), dp(5), dp(5));
        return lp;
    }

    private View buatKartu(Produk p) {
        LinearLayout kartu = new LinearLayout(this);
        kartu.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable latar = latarBulat(Color.WHITE, 16);
        latar.setStroke(dp(1), GARIS);
        kartu.setBackground(latar);
        kartu.setPadding(dp(10), dp(10), dp(10), dp(10));

        FrameLayout bingkaiGambar = new FrameLayout(this);
        GambarProduk gambar = new GambarProduk(this, p.jenisGambar);
        gambar.setContentDescription("Ilustrasi " + p.nama);
        bingkaiGambar.addView(gambar, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, dp(104)));
        if (p.hargaCoret > p.harga) {
            int persen = (int) Math.round(
                    (p.hargaCoret - p.harga) * 100.0 / p.hargaCoret);
            TextView badge = teks("-" + persen + "%", 12, true, Color.WHITE);
            badge.setPadding(dp(8), dp(3), dp(8), dp(3));
            badge.setBackground(latarBulat(MERAH, 10));
            FrameLayout.LayoutParams blp = new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.WRAP_CONTENT,
                    FrameLayout.LayoutParams.WRAP_CONTENT);
            blp.gravity = Gravity.TOP | Gravity.START;
            blp.setMargins(dp(6), dp(6), 0, 0);
            bingkaiGambar.addView(badge, blp);
        }
        kartu.addView(bingkaiGambar);

        TextView nama = teks(p.nama, 15, true, TEKS);
        nama.setMaxLines(2);
        nama.setEllipsize(TextUtils.TruncateAt.END);
        nama.setMinLines(2);
        nama.setPadding(0, dp(8), 0, 0);
        kartu.addView(nama);

        TextView toko = teks(p.toko + " · " + p.dusun, 11, false, REDUP);
        toko.setMaxLines(1);
        toko.setEllipsize(TextUtils.TruncateAt.END);
        kartu.addView(toko);

        TextView kategori = teks(p.kategori, 10, true, HIJAU);
        kategori.setPadding(dp(7), dp(2), dp(7), dp(2));
        kategori.setBackground(latarBulat(HIJAU_MUDA, 9));
        LinearLayout.LayoutParams klp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        klp.setMargins(0, dp(5), 0, dp(2));
        kategori.setLayoutParams(klp);
        kartu.addView(kategori);

        if (p.hargaCoret > p.harga) {
            TextView coret = teks(rupiah(p.hargaCoret), 11, false, REDUP);
            coret.setPaintFlags(coret.getPaintFlags()
                    | android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);
            kartu.addView(coret);
        }
        kartu.addView(teks(rupiah(p.harga) + " / " + p.satuan, 15, true, HIJAU));

        Button tambah = new Button(this);
        tambah.setText("+ Keranjang");
        tambah.setAllCaps(false);
        tambah.setTextSize(13);
        tambah.setTextColor(Color.WHITE);
        tambah.setBackground(latarBulat(ORANYE, 12));
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(42));
        tlp.setMargins(0, dp(8), 0, 0);
        tambah.setLayoutParams(tlp);
        tambah.setOnClickListener(v -> tambahKeKeranjang(p));
        kartu.addView(tambah);

        kartu.setOnClickListener(v -> tampilkanDetail(p));
        return kartu;
    }

    private void tampilkanDetail(Produk p) {
        LinearLayout isi = new LinearLayout(this);
        isi.setOrientation(LinearLayout.VERTICAL);
        isi.setPadding(dp(20), dp(12), dp(20), dp(4));
        GambarProduk gambar = new GambarProduk(this, p.jenisGambar);
        gambar.setContentDescription("Ilustrasi " + p.nama);
        isi.addView(gambar, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(170)));
        TextView rincian = teks(p.deskripsi + "\n\n"
                + "Toko: " + p.toko + " (Dusun " + p.dusun + ")\n"
                + "Kategori: " + p.kategori + "\n"
                + "Harga: " + rupiah(p.harga) + " / " + p.satuan
                + (p.hargaCoret > p.harga
                        ? " (harga coret " + rupiah(p.hargaCoret) + ")" : "")
                + "\n\nCatatan: ini data contoh tahap awal. Pesanan, "
                + "pembayaran online, dan chat penjual aktif setelah server "
                + "produksi siap; sementara COD/simulasi.", 14, false, TEKS);
        rincian.setPadding(0, dp(12), 0, 0);
        isi.addView(rincian);

        new AlertDialog.Builder(this)
                .setTitle(p.nama)
                .setView(isi)
                .setPositiveButton("+ Keranjang", (d, w) -> tambahKeKeranjang(p))
                .setNegativeButton("Tutup", null)
                .show();
    }

    // ---------- Keranjang ----------

    private void tambahKeKeranjang(Produk p) {
        Integer ada = keranjang.get(p);
        keranjang.put(p, ada == null ? 1 : ada + 1);
        segarkanLabelKeranjang();
        Toast.makeText(this, p.nama + " masuk keranjang contoh.",
                Toast.LENGTH_SHORT).show();
    }

    private int totalBarang() {
        int total = 0;
        for (int jumlah : keranjang.values()) {
            total += jumlah;
        }
        return total;
    }

    private void segarkanLabelKeranjang() {
        int total = totalBarang();
        labelKeranjangHeader.setText("Keranjang: " + total);
        navKeranjang.setText(total == 0 ? "Keranjang" : "Keranjang (" + total + ")");
    }

    private View buatHalamanKeranjang() {
        ScrollView gulir = new ScrollView(this);
        isiKeranjangView = new LinearLayout(this);
        isiKeranjangView.setOrientation(LinearLayout.VERTICAL);
        isiKeranjangView.setPadding(dp(16), dp(16), dp(16), dp(24));
        gulir.addView(isiKeranjangView);
        return gulir;
    }

    private void tampilkanKeranjang() {
        isiKeranjangView.removeAllViews();
        isiKeranjangView.addView(teks("Keranjang Saya", 21, true, HIJAU));
        if (keranjang.isEmpty()) {
            TextView kosong = teks("Keranjang masih kosong.\n"
                    + "Ketuk tombol + Keranjang pada produk di Beranda.",
                    14, false, REDUP);
            kosong.setPadding(0, dp(14), 0, 0);
            isiKeranjangView.addView(kosong);
            return;
        }
        long totalHarga = 0;
        for (Map.Entry<Produk, Integer> e : keranjang.entrySet()) {
            Produk p = e.getKey();
            int jumlah = e.getValue();
            long subtotal = p.harga * jumlah;
            totalHarga += subtotal;

            LinearLayout baris = new LinearLayout(this);
            baris.setOrientation(LinearLayout.HORIZONTAL);
            baris.setGravity(Gravity.CENTER_VERTICAL);
            GradientDrawable latar = latarBulat(Color.WHITE, 14);
            latar.setStroke(dp(1), GARIS);
            baris.setBackground(latar);
            baris.setPadding(dp(10), dp(8), dp(12), dp(8));
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            blp.setMargins(0, dp(5), 0, dp(5));
            baris.setLayoutParams(blp);

            GambarProduk gambar = new GambarProduk(this, p.jenisGambar);
            baris.addView(gambar, new LinearLayout.LayoutParams(dp(56), dp(56)));

            LinearLayout tengah = new LinearLayout(this);
            tengah.setOrientation(LinearLayout.VERTICAL);
            tengah.setPadding(dp(10), 0, dp(6), 0);
            TextView nama = teks(p.nama, 14, true, TEKS);
            nama.setMaxLines(2);
            nama.setEllipsize(TextUtils.TruncateAt.END);
            tengah.addView(nama);
            tengah.addView(teks(p.toko + " · " + p.dusun, 11, false, REDUP));
            tengah.addView(teks(jumlah + " × " + rupiah(p.harga),
                    12, false, REDUP));
            baris.addView(tengah, new LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

            baris.addView(teks(rupiah(subtotal), 14, true, HIJAU));
            isiKeranjangView.addView(baris);
        }

        TextView total = teks("Total: " + rupiah(totalHarga), 18, true, TEKS);
        total.setGravity(Gravity.END);
        total.setPadding(0, dp(14), 0, dp(4));
        isiKeranjangView.addView(total);
        TextView catatan = teks("Belum termasuk ongkir kurir desa. "
                + "Data contoh (DEMO), belum terhubung server.",
                12, false, REDUP);
        catatan.setGravity(Gravity.END);
        isiKeranjangView.addView(catatan);

        Button checkout = tombolBesar("Checkout COD (simulasi)", ORANYE);
        final long totalAkhir = totalHarga;
        checkout.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("Checkout COD — simulasi")
                .setMessage("Total belanja contoh: " + rupiah(totalAkhir)
                        + ".\n\nIni masih simulasi: pesanan belum terkirim "
                        + "ke penjual karena server produksi belum siap. "
                        + "Nanti pembayaran bisa COD, QRIS, atau transfer "
                        + "lewat Midtrans setelah server dan pendaftaran "
                        + "selesai.")
                .setPositiveButton("Mengerti", null)
                .show());
        isiKeranjangView.addView(checkout);

        Button kosongkan = tombolBesar("Kosongkan Keranjang", REDUP);
        kosongkan.setOnClickListener(v -> {
            keranjang.clear();
            segarkanLabelKeranjang();
            tampilkanKeranjang();
        });
        isiKeranjangView.addView(kosongkan);
    }

    private Button tombolBesar(String label, int warna) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextSize(15);
        b.setTextColor(Color.WHITE);
        b.setBackground(latarBulat(warna, 14));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(50));
        lp.setMargins(0, dp(12), 0, 0);
        b.setLayoutParams(lp);
        return b;
    }

    // ---------- Akun contoh ----------

    private View buatHalamanAkun() {
        ScrollView gulir = new ScrollView(this);
        LinearLayout isi = new LinearLayout(this);
        isi.setOrientation(LinearLayout.VERTICAL);
        isi.setPadding(dp(16), dp(16), dp(16), dp(24));
        isi.addView(teks("Akun Saya", 21, true, HIJAU));
        TextView rincian = teks("Halaman akun contoh (DEMO).\n\n"
                + "Nanti di sini warga mendaftar dengan nama pribadi, lalu "
                + "bisa membuka toko/lapak sendiri setelah verifikasi KTP "
                + "oleh pengelola. Belanja tetap memakai nama pribadi.\n\n"
                + "Akun per pengguna aktif setelah server produksi siap.",
                14, false, TEKS);
        rincian.setPadding(0, dp(12), 0, 0);
        isi.addView(rincian);
        gulir.addView(isi);
        return gulir;
    }

    // ---------- Pembantu ----------

    private TextView teks(String isi, int ukuran, boolean tebal, int warna) {
        TextView t = new TextView(this);
        t.setText(isi);
        t.setTextSize(ukuran);
        t.setTextColor(warna);
        if (tebal) {
            t.setTypeface(Typeface.DEFAULT_BOLD);
        }
        return t;
    }

    private LinearLayout.LayoutParams bobot() {
        return new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
    }

    private GradientDrawable latarBulat(int warna, int radiusDp) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(warna);
        d.setCornerRadius(dp(radiusDp));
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
                "Sembako", 72000, 0, "karung", "beras",
                "Beras pulen hasil panen warga, dikemas 5 kg."));
        daftar.add(new Produk("Gas LPG 3 kg", "Warung Bu Teti", "Krajan 1",
                "Kebutuhan Rumah", 22000, 25000, "tabung", "gas",
                "Gas melon 3 kg, tukar tabung kosong."));
        daftar.add(new Produk("Sayur Bayam Segar", "Kebun Pak Dedi", "Krajan 2",
                "Sayur & Buah", 5000, 0, "ikat", "bayam",
                "Bayam dipetik pagi hari dari kebun sendiri."));
        daftar.add(new Produk("Cabai Rawit Merah", "Kebun Pak Dedi", "Krajan 2",
                "Sayur & Buah", 38000, 0, "kg", "cabai",
                "Cabai rawit segar, bisa beli seperempat kilo."));
        daftar.add(new Produk("Telur Ayam Kampung", "Peternakan Bu Sari", "Lampeni",
                "Daging/Ikan/Telur", 28000, 0, "kg", "telur",
                "Telur ayam kampung dari kandang rumahan."));
        daftar.add(new Produk("Ikan Lele Segar", "Kolam Pak Ujang", "Lampeni",
                "Daging/Ikan/Telur", 24000, 0, "kg", "lele",
                "Lele hidup dari kolam, dibersihkan bila diminta."));
        daftar.add(new Produk("Nasi Goreng Toping Tempe", "Dapur Bu Entin", "Turi",
                "Makanan Siap Saji", 12000, 0, "porsi", "nasgor",
                "Nasi goreng rumahan dengan toping tempe bumbu kecap manis-gurih "
                        + "dan jeruk limo. Dibuat saat dipesan."));
        daftar.add(new Produk("Nasi Rames Ayam Goreng", "Dapur Bu Entin", "Turi",
                "Makanan Siap Saji", 15000, 18000, "porsi", "rames",
                "Nasi rames lengkap dengan ayam goreng dan sambal."));
        daftar.add(new Produk("Es Teh Manis Jumbo", "Kedai Teh Neng Rina", "Kurutug",
                "Makanan Siap Saji", 5000, 6000, "gelas", "esteh",
                "Es teh manis gelas jumbo, biang teh diseduh tiap pagi."));
        daftar.add(new Produk("Pupuk Organik Kompos", "Kelompok Tani Mekar", "Kurutug",
                "Pertanian", 35000, 0, "karung", "kompos",
                "Kompos matang dari kotoran ternak dan sisa tanaman."));
        daftar.add(new Produk("Benih Padi Unggul", "Kelompok Tani Mekar", "Kurutug",
                "Pertanian", 65000, 0, "kg", "benih",
                "Benih padi bersertifikat untuk musim tanam berikutnya."));
        daftar.add(new Produk("Jasa Servis Motor Panggilan", "Bengkel Kang Asep", "Krajan 1",
                "Jasa", 50000, 0, "kunjungan", "servis",
                "Servis ringan dan ganti oli di rumah, area desa."));
        return daftar;
    }

    private static final class Produk {
        final String nama;
        final String toko;
        final String dusun;
        final String kategori;
        final long harga;
        final long hargaCoret;
        final String satuan;
        final String jenisGambar;
        final String deskripsi;

        Produk(String nama, String toko, String dusun, String kategori,
               long harga, long hargaCoret, String satuan, String jenisGambar,
               String deskripsi) {
            this.nama = nama;
            this.toko = toko;
            this.dusun = dusun;
            this.kategori = kategori;
            this.harga = harga;
            this.hargaCoret = hargaCoret;
            this.satuan = satuan;
            this.jenisGambar = jenisGambar;
            this.deskripsi = deskripsi;
        }
    }

    /**
     * Ilustrasi produk yang digambar programatis dengan Canvas.
     * Dipakai karena repo hanya menyimpan file teks (tidak ada foto biner)
     * dan agar aplikasi tetap ringan serta berjalan offline. Ini ilustrasi,
     * bukan foto asli produk.
     */
    private static final class GambarProduk extends View {
        private final String jenis;
        private final Paint cat = new Paint(Paint.ANTI_ALIAS_FLAG);

        GambarProduk(Activity konteks, String jenis) {
            super(konteks);
            this.jenis = jenis;
        }

        @Override
        protected void onDraw(Canvas kanvas) {
            super.onDraw(kanvas);
            float w = getWidth();
            float h = getHeight();
            float cx = w / 2f;
            float cy = h / 2f;
            float s = Math.min(w, h);

            // Latar pastel + lingkaran matahari + tanah
            cat.setStyle(Paint.Style.FILL);
            cat.setColor(warnaLatar());
            kanvas.drawRoundRect(new RectF(0, 0, w, h), s * 0.08f, s * 0.08f, cat);
            cat.setColor(Color.rgb(255, 213, 79));
            kanvas.drawCircle(w * 0.82f, h * 0.2f, s * 0.09f, cat);
            cat.setColor(Color.rgb(165, 214, 167));
            kanvas.drawOval(new RectF(-w * 0.2f, h * 0.78f, w * 1.2f, h * 1.25f), cat);

            switch (jenis) {
                case "beras": gambarKarung(kanvas, cx, cy, s,
                        Color.rgb(245, 222, 179), HIJAU, "BERAS"); break;
                case "kompos": gambarKarung(kanvas, cx, cy, s,
                        Color.rgb(188, 140, 96), Color.rgb(94, 58, 0), "KOMPOS"); break;
                case "benih": gambarBenih(kanvas, cx, cy, s); break;
                case "gas": gambarGas(kanvas, cx, cy, s); break;
                case "bayam": gambarBayam(kanvas, cx, cy, s); break;
                case "cabai": gambarCabai(kanvas, cx, cy, s); break;
                case "telur": gambarTelur(kanvas, cx, cy, s); break;
                case "lele": gambarLele(kanvas, cx, cy, s); break;
                case "nasgor": gambarPiring(kanvas, cx, cy, s,
                        Color.rgb(216, 140, 60), true); break;
                case "rames": gambarPiring(kanvas, cx, cy, s,
                        Color.WHITE, false); break;
                case "esteh": gambarEsTeh(kanvas, cx, cy, s); break;
                case "servis": gambarServis(kanvas, cx, cy, s); break;
                default: gambarKarung(kanvas, cx, cy, s,
                        Color.WHITE, HIJAU, ""); break;
            }
        }

        private int warnaLatar() {
            switch (jenis) {
                case "bayam": case "benih": return Color.rgb(232, 245, 233);
                case "cabai": case "nasgor": case "rames":
                    return Color.rgb(255, 243, 224);
                case "lele": return Color.rgb(227, 242, 253);
                case "esteh": return Color.rgb(255, 248, 225);
                case "gas": case "servis": return Color.rgb(236, 239, 241);
                default: return Color.rgb(255, 248, 231);
            }
        }

        private void gambarKarung(Canvas k, float cx, float cy, float s,
                                  int warna, int warnaLabel, String label) {
            cat.setColor(warna);
            k.drawRoundRect(new RectF(cx - s * 0.26f, cy - s * 0.3f,
                    cx + s * 0.26f, cy + s * 0.34f), s * 0.09f, s * 0.09f, cat);
            cat.setColor(warnaLabel);
            k.drawRect(cx - s * 0.26f, cy - s * 0.3f, cx + s * 0.26f,
                    cy - s * 0.18f, cat);
            cat.setColor(Color.WHITE);
            cat.setTextAlign(Paint.Align.CENTER);
            cat.setTypeface(Typeface.DEFAULT_BOLD);
            cat.setTextSize(s * 0.11f);
            k.drawText(label, cx, cy + s * 0.08f, cat);
            cat.setColor(Color.rgb(255, 213, 79));
            k.drawCircle(cx, cy + s * 0.2f, s * 0.055f, cat);
        }

        private void gambarBenih(Canvas k, float cx, float cy, float s) {
            gambarKarung(k, cx, cy + s * 0.06f, s * 0.92f,
                    Color.rgb(200, 230, 201), HIJAU, "BENIH");
            // Tunas di atas karung
            cat.setColor(HIJAU);
            cat.setStrokeWidth(s * 0.035f);
            cat.setStyle(Paint.Style.STROKE);
            k.drawLine(cx, cy - s * 0.18f, cx, cy - s * 0.36f, cat);
            cat.setStyle(Paint.Style.FILL);
            daun(k, cx - s * 0.1f, cy - s * 0.38f, s * 0.16f, -35);
            daun(k, cx + s * 0.1f, cy - s * 0.4f, s * 0.16f, 35);
        }

        private void daun(Canvas k, float x, float y, float panjang, float sudut) {
            k.save();
            k.translate(x, y);
            k.rotate(sudut);
            cat.setColor(Color.rgb(67, 160, 71));
            k.drawOval(new RectF(-panjang * 0.32f, -panjang,
                    panjang * 0.32f, 0), cat);
            k.restore();
        }

        private void gambarGas(Canvas k, float cx, float cy, float s) {
            cat.setColor(Color.rgb(56, 142, 60));
            k.drawRoundRect(new RectF(cx - s * 0.24f, cy - s * 0.22f,
                    cx + s * 0.24f, cy + s * 0.36f), s * 0.16f, s * 0.16f, cat);
            cat.setColor(Color.rgb(27, 94, 52));
            k.drawRoundRect(new RectF(cx - s * 0.1f, cy - s * 0.36f,
                    cx + s * 0.1f, cy - s * 0.2f), s * 0.04f, s * 0.04f, cat);
            cat.setColor(Color.rgb(255, 213, 79));
            k.drawCircle(cx, cy - s * 0.38f, s * 0.06f, cat);
            cat.setColor(Color.WHITE);
            cat.setTextAlign(Paint.Align.CENTER);
            cat.setTypeface(Typeface.DEFAULT_BOLD);
            cat.setTextSize(s * 0.13f);
            k.drawText("LPG", cx, cy + s * 0.12f, cat);
            cat.setTextSize(s * 0.1f);
            k.drawText("3 kg", cx, cy + s * 0.26f, cat);
        }

        private void gambarBayam(Canvas k, float cx, float cy, float s) {
            cat.setColor(Color.rgb(46, 125, 50));
            cat.setStrokeWidth(s * 0.03f);
            cat.setStyle(Paint.Style.STROKE);
            for (int i = -2; i <= 2; i++) {
                k.drawLine(cx + i * s * 0.05f, cy + s * 0.36f,
                        cx + i * s * 0.13f, cy - s * 0.05f, cat);
            }
            cat.setStyle(Paint.Style.FILL);
            for (int i = -2; i <= 2; i++) {
                daun(k, cx + i * s * 0.13f, cy - s * 0.02f, s * 0.3f, i * 18);
            }
            cat.setColor(ORANYE);
            k.drawRoundRect(new RectF(cx - s * 0.14f, cy + s * 0.24f,
                    cx + s * 0.14f, cy + s * 0.36f), s * 0.03f, s * 0.03f, cat);
        }

        private void gambarCabai(Canvas k, float cx, float cy, float s) {
            for (int i = -1; i <= 1; i++) {
                float x = cx + i * s * 0.2f;
                Path cabai = new Path();
                cabai.moveTo(x - s * 0.07f, cy - s * 0.24f);
                cabai.quadTo(x + s * 0.16f, cy + s * 0.02f, x, cy + s * 0.36f);
                cabai.quadTo(x - s * 0.12f, cy + s * 0.02f, x - s * 0.07f,
                        cy - s * 0.24f);
                cat.setColor(MERAH);
                k.drawPath(cabai, cat);
                cat.setColor(Color.rgb(46, 125, 50));
                k.drawOval(new RectF(x - s * 0.09f, cy - s * 0.34f,
                        x + s * 0.09f, cy - s * 0.2f), cat);
            }
        }

        private void gambarTelur(Canvas k, float cx, float cy, float s) {
            cat.setColor(Color.rgb(215, 204, 200));
            k.drawRoundRect(new RectF(cx - s * 0.36f, cy + s * 0.08f,
                    cx + s * 0.36f, cy + s * 0.34f), s * 0.05f, s * 0.05f, cat);
            float[] xs = {-0.24f, 0f, 0.24f};
            for (float dx : xs) {
                cat.setColor(Color.rgb(255, 241, 220));
                k.drawOval(new RectF(cx + dx * s - s * 0.11f, cy - s * 0.3f,
                        cx + dx * s + s * 0.11f, cy + s * 0.12f), cat);
                cat.setColor(Color.rgb(255, 183, 77));
                k.drawCircle(cx + dx * s, cy - s * 0.06f, s * 0.045f, cat);
            }
        }

        private void gambarLele(Canvas k, float cx, float cy, float s) {
            cat.setColor(Color.rgb(69, 90, 100));
            k.drawOval(new RectF(cx - s * 0.38f, cy - s * 0.14f,
                    cx + s * 0.24f, cy + s * 0.16f), cat);
            Path ekor = new Path();
            ekor.moveTo(cx + s * 0.2f, cy);
            ekor.lineTo(cx + s * 0.42f, cy - s * 0.18f);
            ekor.lineTo(cx + s * 0.42f, cy + s * 0.2f);
            ekor.close();
            k.drawPath(ekor, cat);
            cat.setColor(Color.WHITE);
            k.drawCircle(cx - s * 0.26f, cy - s * 0.04f, s * 0.045f, cat);
            cat.setColor(TEKS);
            k.drawCircle(cx - s * 0.26f, cy - s * 0.04f, s * 0.022f, cat);
            // Kumis lele
            cat.setColor(Color.rgb(69, 90, 100));
            cat.setStrokeWidth(s * 0.02f);
            cat.setStyle(Paint.Style.STROKE);
            k.drawLine(cx - s * 0.36f, cy + s * 0.04f, cx - s * 0.48f,
                    cy + s * 0.14f, cat);
            k.drawLine(cx - s * 0.36f, cy - s * 0.02f, cx - s * 0.48f,
                    cy - s * 0.1f, cat);
            cat.setStyle(Paint.Style.FILL);
            // Gelembung
            cat.setColor(Color.rgb(144, 202, 249));
            k.drawCircle(cx - s * 0.3f, cy - s * 0.3f, s * 0.04f, cat);
            k.drawCircle(cx - s * 0.18f, cy - s * 0.4f, s * 0.03f, cat);
        }

        private void gambarPiring(Canvas k, float cx, float cy, float s,
                                  int warnaNasi, boolean tempe) {
            cat.setColor(Color.WHITE);
            k.drawOval(new RectF(cx - s * 0.42f, cy - s * 0.2f,
                    cx + s * 0.42f, cy + s * 0.34f), cat);
            cat.setColor(Color.rgb(224, 224, 224));
            k.drawOval(new RectF(cx - s * 0.34f, cy - s * 0.13f,
                    cx + s * 0.34f, cy + s * 0.27f), cat);
            cat.setColor(warnaNasi);
            k.drawOval(new RectF(cx - s * 0.3f, cy - s * 0.24f,
                    cx + s * 0.14f, cy + s * 0.14f), cat);
            if (tempe) {
                cat.setColor(Color.rgb(141, 85, 36));
                float[][] kotak = {{-0.16f, -0.1f}, {0.02f, -0.14f},
                        {-0.06f, 0.02f}, {0.12f, 0f}};
                for (float[] p : kotak) {
                    k.drawRoundRect(new RectF(cx + p[0] * s, cy + p[1] * s,
                            cx + (p[0] + 0.13f) * s, cy + (p[1] + 0.1f) * s),
                            s * 0.02f, s * 0.02f, cat);
                }
                cat.setColor(Color.rgb(124, 179, 66));
                k.drawCircle(cx + s * 0.26f, cy - s * 0.08f, s * 0.09f, cat);
                cat.setColor(Color.rgb(220, 237, 200));
                k.drawCircle(cx + s * 0.26f, cy - s * 0.08f, s * 0.055f, cat);
            } else {
                // Ayam goreng
                cat.setColor(Color.rgb(183, 105, 35));
                k.drawOval(new RectF(cx + s * 0.08f, cy - s * 0.2f,
                        cx + s * 0.34f, cy + s * 0.1f), cat);
                cat.setColor(Color.WHITE);
                k.drawCircle(cx + s * 0.34f, cy + s * 0.12f, s * 0.045f, cat);
                // Sambal
                cat.setColor(MERAH);
                k.drawCircle(cx - s * 0.2f, cy + s * 0.16f, s * 0.07f, cat);
            }
        }

        private void gambarEsTeh(Canvas k, float cx, float cy, float s) {
            // Sedotan
            cat.setColor(MERAH);
            cat.setStrokeWidth(s * 0.045f);
            cat.setStyle(Paint.Style.STROKE);
            k.drawLine(cx + s * 0.08f, cy - s * 0.42f, cx - s * 0.02f,
                    cy + s * 0.1f, cat);
            cat.setStyle(Paint.Style.FILL);
            // Gelas
            Path gelas = new Path();
            gelas.moveTo(cx - s * 0.24f, cy - s * 0.28f);
            gelas.lineTo(cx + s * 0.24f, cy - s * 0.28f);
            gelas.lineTo(cx + s * 0.18f, cy + s * 0.38f);
            gelas.lineTo(cx - s * 0.18f, cy + s * 0.38f);
            gelas.close();
            cat.setColor(Color.rgb(255, 167, 38));
            k.drawPath(gelas, cat);
            cat.setColor(Color.rgb(255, 213, 79));
            k.drawRect(cx - s * 0.235f, cy - s * 0.28f, cx + s * 0.235f,
                    cy - s * 0.16f, cat);
            // Es batu
            cat.setColor(Color.argb(200, 255, 255, 255));
            k.drawRoundRect(new RectF(cx - s * 0.14f, cy - s * 0.08f,
                    cx - s * 0.02f, cy + s * 0.05f), s * 0.02f, s * 0.02f, cat);
            k.drawRoundRect(new RectF(cx + s * 0.03f, cy + s * 0.08f,
                    cx + s * 0.15f, cy + s * 0.2f), s * 0.02f, s * 0.02f, cat);
        }

        private void gambarServis(Canvas k, float cx, float cy, float s) {
            // Roda gigi
            cat.setColor(Color.rgb(120, 144, 156));
            for (int i = 0; i < 8; i++) {
                double sudut = Math.toRadians(i * 45);
                float x = cx + (float) Math.cos(sudut) * s * 0.3f;
                float y = cy + (float) Math.sin(sudut) * s * 0.3f;
                k.drawCircle(x, y, s * 0.09f, cat);
            }
            k.drawCircle(cx, cy, s * 0.3f, cat);
            cat.setColor(Color.rgb(236, 239, 241));
            k.drawCircle(cx, cy, s * 0.15f, cat);
            // Kunci pas miring
            k.save();
            k.translate(cx, cy);
            k.rotate(40);
            cat.setColor(ORANYE);
            k.drawRoundRect(new RectF(-s * 0.05f, -s * 0.05f,
                    s * 0.05f, s * 0.42f), s * 0.04f, s * 0.04f, cat);
            k.drawCircle(0, -s * 0.12f, s * 0.13f, cat);
            cat.setColor(Color.rgb(236, 239, 241));
            k.drawCircle(0, -s * 0.12f, s * 0.07f, cat);
            k.restore();
        }
    }
}
