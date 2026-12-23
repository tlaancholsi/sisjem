package com.sisjem.ui;

import com.sisjem.dao.*;
import com.sisjem.model.*;
import com.sisjem.service.JemaatService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.util.List;
import java.util.function.Supplier;
import com.sisjem.util.ComboBoxPencarian;
/**
 * Dashboard utama SISJEM.
 * Seluruh menu menggunakan data dari database db_sisjem.
 */
public class DashboardView extends BorderPane {
    private final Stage stage;
    private final Pengguna pengguna;
    private final JemaatService service;
    private final RayonDAO rayonDAO = new RayonDAO();
    private final KeluargaDAO keluargaDAO = new KeluargaDAO();
    private final JemaatDAO jemaatDAO = new JemaatDAO();

    private final VBox sidebar = new VBox(7);
    private final VBox areaKonten = new VBox(18);
    private final Label judulHalaman = new Label("Dashboard");
    private boolean sidebarRingkas = false;

    private final TableView<Jemaat> tabelJemaat = new TableView<>();
    private final TableView<Keluarga> tabelKeluarga = new TableView<>();
    private final TableView<Rayon> tabelRayon = new TableView<>();

    private final String NAV = "-fx-background-color: transparent; -fx-text-fill: #dce6f5; -fx-font-size: 13px; -fx-alignment: CENTER_LEFT; -fx-padding: 12 14; -fx-background-radius: 8;";
    private final String BTN = "-fx-background-color: #2459a6; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 7; -fx-padding: 9 15;";
    private final String LIGHT_BTN = "-fx-background-color: #eaf0f8; -fx-text-fill: #24466f; -fx-font-weight: bold; -fx-background-radius: 7; -fx-padding: 9 14;";

    public DashboardView(Stage stage, Pengguna pengguna, JemaatService service) {
        this.stage=stage; this.pengguna=pengguna; this.service=service;
        setStyle("-fx-background-color: #f4f7fb;");
        buatHeader();
        buatSidebar();
        setCenter(areaKonten);
        tampilkanDashboard();
    }

    private void buatHeader() {
        Label brand=new Label("SISJEM");
        brand.setStyle("-fx-font-size:20px;-fx-font-weight: bold;-fx-text-fill:white;");
        Label sub=new Label("SISTEM INFORMASI PENDATAAN JEMAAT  /  GMIT PAULUS KUPANG");
        sub.setStyle("-fx-font-size:10px;-fx-text-fill:#c7d5e8;");
        VBox kiri=new VBox(2,brand,sub);
        Label akun=new Label(pengguna.getUsername()+"  •  "+pengguna.getHakAkses());
        akun.setStyle("-fx-text-fill:white;-fx-font-size:12px;");
        HBox header=new HBox(kiri,new Region(),akun);
        header.setAlignment(Pos.CENTER_LEFT); HBox.setHgrow(header.getChildren().get(1),Priority.ALWAYS);
        header.setPadding(new Insets(14,24,14,24));
        header.setStyle("-fx-background-color:#172b4d;");
        setTop(header);
    }

    private void buatSidebar() {
        sidebar.setPadding(new Insets(18,12,18,12));
        sidebar.setPrefWidth(225); sidebar.setMinWidth(225);
        sidebar.setStyle("-fx-background-color:#203b63;");
        Label menu=new Label("MENU UTAMA");
        menu.setStyle("-fx-text-fill:#91a8c8;-fx-font-size:10px;-fx-font-weight:bold;-fx-padding:5 12 8 12;");
        Button toggle=new Button("☰");
        toggle.setMaxWidth(Double.MAX_VALUE);
        toggle.setStyle(NAV);
        toggle.setOnAction(e->{
            sidebarRingkas=!sidebarRingkas;
            sidebar.setPrefWidth(sidebarRingkas?78:225);
            sidebar.setMinWidth(sidebarRingkas?78:225);
            toggle.setText(sidebarRingkas?"☰":"☰   Kecilkan menu");
            for(javafx.scene.Node n:sidebar.getChildren()){
                if(n instanceof Button b && b.getUserData() instanceof String full){
                    String icon=(String)b.getProperties().get("icon");
                    b.setText(sidebarRingkas?icon:full);
                    b.setTooltip(new Tooltip(full));
                }
            }
        });
        sidebar.getChildren().addAll(toggle,menu);
        tambahNavigasi("⌂","Dashboard",this::tampilkanDashboard);
        tambahNavigasi("♙","Data Jemaat",this::tampilkanJemaat);
        tambahNavigasi("▤","Data Keluarga",this::tampilkanKeluarga);
        tambahNavigasi("▦","Data Rayon",this::tampilkanRayon);
        tambahNavigasi("▧","Laporan",this::tampilkanLaporan);
        Region ruang=new Region();VBox.setVgrow(ruang,Priority.ALWAYS);
        Label garis=new Label("────────────────");
        garis.setStyle("-fx-text-fill:#496487;");
        Label identitas=new Label("GMIT Paulus Kupang");
        identitas.setStyle("-fx-text-fill:#b8c9df;-fx-font-size:11px;");
        Button keluar=new Button("⇥   Keluar");
        keluar.setMaxWidth(Double.MAX_VALUE);keluar.setStyle(NAV);
        keluar.setOnAction(e->{
            stage.setScene(new Scene(new LoginView(stage,new PenggunaDAO(),service),1100,700));
            stage.setTitle("SISJEM - Login");stage.show();
        });
        sidebar.getChildren().addAll(ruang,garis,identitas,keluar);
        setLeft(sidebar);
    }

    private void tambahNavigasi(String icon,String nama,Runnable aksi) {
        Button b=new Button(icon+"   "+nama);
        b.setMaxWidth(Double.MAX_VALUE);b.setStyle(NAV);b.setUserData(icon+"   "+nama);
        b.getProperties().put("icon",icon);
        b.setTooltip(new Tooltip(nama));
        b.setOnAction(e->aksi.run());
        b.setOnMouseEntered(e->b.setStyle(NAV+"-fx-background-color:#31527f;"));
        b.setOnMouseExited(e->b.setStyle(NAV));
        sidebar.getChildren().add(b);
    }

    private void siapkanKonten(String judul,String deskripsi) {
        areaKonten.getChildren().clear();
        areaKonten.setPadding(new Insets(28,32,30,32));
        areaKonten.setFillWidth(true);
        judulHalaman.setText(judul);
        Label title=new Label(judul);
        title.setStyle("-fx-font-size:25px;-fx-font-weight:bold;-fx-text-fill:#1c2f49;");
        Label desc=new Label(deskripsi);
        desc.setStyle("-fx-font-size:12px;-fx-text-fill:#718096;");
        areaKonten.getChildren().addAll(title,desc);
    }

    private VBox kartuStatistik(String label,String nilai,String catatan) {
        Label l=new Label(label.toUpperCase());
        l.setStyle("-fx-text-fill:#718096;-fx-font-size:10px;-fx-font-weight:bold;");
        Label v=new Label(nilai);
        v.setStyle("-fx-text-fill:#1d3557;-fx-font-size:28px;-fx-font-weight:bold;");
        Label c=new Label(catatan);
        c.setStyle("-fx-text-fill:#8794a6;-fx-font-size:10px;");
        VBox card=new VBox(8,l,v,c);
        card.setPadding(new Insets(18));card.setMinWidth(150);
        card.setStyle("-fx-background-color:white;-fx-background-radius:12;-fx-border-color:#e7edf5;-fx-border-radius:12;");
        HBox.setHgrow(card,Priority.ALWAYS);
        return card;
    }

    private void tampilkanDashboard() {
        siapkanKonten("Dashboard","Ringkasan informasi jemaat GMIT Paulus Kupang.");
        try {
            int totalJemaat=service.total(), totalKeluarga=keluargaDAO.total(), totalRayon=rayonDAO.total();
            HBox cards=new HBox(14,
                kartuStatistik("Total Jemaat",String.valueOf(totalJemaat),"Data jemaat terdaftar"),
                kartuStatistik("Total Keluarga",String.valueOf(totalKeluarga),"Kepala keluarga terdata"),
                kartuStatistik("Total Rayon",String.valueOf(totalRayon),"Wilayah pelayanan")
            );
            Label section=new Label("Daftar Rayon");
            section.setStyle("-fx-font-size:16px;-fx-font-weight:bold;-fx-text-fill:#263b57;");
            TableView<Rayon> ringkas=tabelRayon();
            ringkas.setPrefHeight(300);
            areaKonten.getChildren().addAll(cards,section,ringkas);
            VBox.setVgrow(ringkas,Priority.ALWAYS);
        } catch(Exception ex){pesanError("Gagal memuat dashboard",ex);}
    }

    private void tampilkanJemaat() {
        siapkanKonten("Data Jemaat","Kelola informasi pribadi jemaat yang terdaftar.");
        TextField cari=new TextField();cari.setPromptText("Cari nama jemaat atau NIK...");
        Button tombolCari=tombol("Cari",true), reset=tombol("Muat ulang",false);
        HBox pencarian=new HBox(9,cari,tombolCari,reset);HBox.setHgrow(cari,Priority.ALWAYS);
        TableView<Jemaat> t=tabelJemaat();
        t.setOnMouseClicked(e->{if(e.getClickCount()==1){Jemaat dipilih=t.getSelectionModel().getSelectedItem();if(dipilih!=null)bukaDetailJemaat(dipilih);}});
        Button tambah=tombol("+ Tambah Jemaat",true), edit=tombol("Edit",false), hapus=tombol("Hapus",false);
        tambah.setOnAction(e->formJemaat(null));
        edit.setOnAction(e->{Jemaat x=t.getSelectionModel().getSelectedItem();if(x==null)pesan("Pilih Data","Pilih jemaat yang ingin diedit.");else formJemaat(x);});
        hapus.setOnAction(e->hapusJemaat());
        tombolCari.setOnAction(e->{try{t.setItems(FXCollections.observableArrayList(service.cari(cari.getText().trim())));}catch(Exception ex){pesanError("Pencarian gagal",ex);}});
        reset.setOnAction(e->{cari.clear();muatJemaat();});
        HBox aksi=new HBox(8,tambah,edit,hapus);
        areaKonten.getChildren().addAll(pencarian,t,aksi);VBox.setVgrow(t,Priority.ALWAYS);
        muatJemaat();
    }

    private TableView<Jemaat> tabelJemaat() {
        TableColumn<Jemaat,String> nama=kolomJ("Nama Jemaat",x->x.getNamaJemaat());
        TableColumn<Jemaat,String> nik=kolomJ("NIK",x->kosong(x.getNik()));
        TableColumn<Jemaat,String> jk=kolomJ("Jenis Kelamin",x->kosong(x.getJenisKelamin()));
        TableColumn<Jemaat,String> kerja=kolomJ("Pekerjaan",x->kosong(x.getPekerjaan()));
        TableColumn<Jemaat,String> rayon=kolomJ("Rayon",x->kosong(x.getNamaRayon()));
        tabelJemaat.getColumns().setAll(java.util.List.of(nama,nik,jk,kerja,rayon));
        gayaTabel(tabelJemaat);return tabelJemaat;
    }

    private void tampilkanKeluarga() {
        siapkanKonten("Data Keluarga","Kelola nomor kartu keluarga, kepala keluarga, alamat, dan rayon.");
        TextField cari=new TextField();cari.setPromptText("Cari nomor KK, kepala keluarga, atau rayon...");
        Button cariBtn=tombol("Cari",true), reset=tombol("Muat ulang",false);
        TableView<Keluarga> t=tabelKeluarga();
        Button tambah=tombol("+ Tambah Keluarga",true),edit=tombol("Edit",false),hapus=tombol("Hapus",false);
        tambah.setOnAction(e->formKeluarga(null));
        edit.setOnAction(e->{Keluarga k=t.getSelectionModel().getSelectedItem();if(k==null)pesan("Pilih Data","Pilih keluarga yang ingin diedit.");else formKeluarga(k);});
        hapus.setOnAction(e->hapusKeluarga());
        cariBtn.setOnAction(e->{try{String q=cari.getText().toLowerCase();List<Keluarga> data=keluargaDAO.semua().stream().filter(k->(kosong(k.getNoKK())+" "+kosong(k.getKepalaKeluarga())+" "+kosong(k.getNamaRayon())).toLowerCase().contains(q)).toList();t.setItems(FXCollections.observableArrayList(data));}catch(Exception ex){pesanError("Pencarian gagal",ex);}});
        reset.setOnAction(e->{cari.clear();muatKeluarga();});
        HBox search=new HBox(9,cari,cariBtn,reset);HBox.setHgrow(cari,Priority.ALWAYS);
        areaKonten.getChildren().addAll(search,t,new HBox(8,tambah,edit,hapus));VBox.setVgrow(t,Priority.ALWAYS);
        muatKeluarga();
    }

    private TableView<Keluarga> tabelKeluarga() {
        TableColumn<Keluarga,String> kk=kolomK("Nomor KK",x->kosong(x.getNoKK()));
        TableColumn<Keluarga,String> kepala=kolomK("Kepala Keluarga",Keluarga::getKepalaKeluarga);
        TableColumn<Keluarga,String> alamat=kolomK("Alamat",x->kosong(x.getAlamat()));
        TableColumn<Keluarga,String> rayon=kolomK("Rayon",Keluarga::getNamaRayon);
        tabelKeluarga.getColumns().setAll(java.util.List.of(kk,kepala,alamat,rayon));
        gayaTabel(tabelKeluarga);return tabelKeluarga;
    }

    private void tampilkanRayon() {
        siapkanKonten("Data Rayon","Kelola wilayah pelayanan jemaat GMIT Paulus Kupang.");
        TextField cari=new TextField();cari.setPromptText("Cari nama rayon...");
        Button cariBtn=tombol("Cari",true),reset=tombol("Muat ulang",false);
        TableView<Rayon> t=tabelRayon();
        t.setOnMouseClicked(e->{if(e.getClickCount()==2){Rayon dipilih=t.getSelectionModel().getSelectedItem();if(dipilih!=null)bukaDetailRayon(dipilih);}});
        Button tambah=tombol("+ Tambah Rayon",true),edit=tombol("Edit",false),hapus=tombol("Hapus",false);
        tambah.setOnAction(e->formRayon(null,null));
        edit.setOnAction(e->{Rayon r=t.getSelectionModel().getSelectedItem();if(r==null)pesan("Pilih Data","Pilih rayon yang ingin diedit.");else formRayon(r,null);});
        hapus.setOnAction(e->hapusRayon());
        cariBtn.setOnAction(e->{try{String q=cari.getText().toLowerCase();t.setItems(FXCollections.observableArrayList(rayonDAO.semua().stream().filter(r->(kosong(r.getNamaRayon())+" "+kosong(r.getKeterangan())).toLowerCase().contains(q)).toList()));}catch(Exception ex){pesanError("Pencarian gagal",ex);}});
        reset.setOnAction(e->{cari.clear();muatRayon();});
        HBox search=new HBox(9,cari,cariBtn,reset);HBox.setHgrow(cari,Priority.ALWAYS);
        areaKonten.getChildren().addAll(search,t,new HBox(8,tambah,edit,hapus));VBox.setVgrow(t,Priority.ALWAYS);
        muatRayon();
    }

    private TableView<Rayon> tabelRayon() {
        TableColumn<Rayon,String> nama=kolomR("Nama Rayon",Rayon::getNamaRayon);
        TableColumn<Rayon,String> koor=kolomR("Koordinator",x->kosong(x.getNamaKoordinator()));
        TableColumn<Rayon,String> sek=kolomR("Sekretaris",x->kosong(x.getNamaSekretaris()));
        TableColumn<Rayon,String> bend=kolomR("Bendahara",x->kosong(x.getNamaBendahara()));
        TableColumn<Rayon,String> ket=kolomR("Keterangan",x->kosong(x.getKeterangan()));
        tabelRayon.getColumns().setAll(java.util.List.of(nama,koor,sek,bend,ket));
        gayaTabel(tabelRayon);return tabelRayon;
    }

    private void bukaDetailRayon(Rayon rayon) {
        try {
            Rayon data=rayonDAO.semua().stream().filter(r->r.getIdRayon()==rayon.getIdRayon()).findFirst().orElse(rayon);
            List<Jemaat> anggota=jemaatDAO.anggotaRayon(data.getIdRayon());
            siapkanKonten(data.getNamaRayon(),"Detail pengurus dan daftar jemaat dalam rayon ini.");
            HBox pengurus=new HBox(12,
                kartuStatistik("Koordinator",kosong(data.getNamaKoordinator()),"Pengurus rayon"),
                kartuStatistik("Sekretaris",kosong(data.getNamaSekretaris()),"Pengurus rayon"),
                kartuStatistik("Bendahara",kosong(data.getNamaBendahara()),"Pengurus rayon"));
            Label total=new Label("Daftar Jemaat ("+anggota.size()+") — kepala keluarga ditampilkan lebih dahulu pada setiap keluarga");
            total.setStyle("-fx-font-size:15px;-fx-font-weight:bold;-fx-text-fill:#263b57;");
            TableView<Jemaat> tabel=new TableView<>(FXCollections.observableArrayList(anggota));
            TableColumn<Jemaat,String> kk=kolomJ("Kepala Keluarga",x->kosong(x.getKepalaKeluarga()));
            TableColumn<Jemaat,String> nama=kolomJ("Nama Jemaat",Jemaat::getNamaJemaat);
            TableColumn<Jemaat,String> status=kolomJ("Hubungan",x->kosong(x.getStatusDalamKeluarga()));
            TableColumn<Jemaat,String> no=kolomJ("No. KK",x->kosong(x.getNoKK()));
            TableColumn<Jemaat,String> jk=kolomJ("Jenis Kelamin",x->kosong(x.getJenisKelamin()));
            tabel.getColumns().setAll(java.util.List.of(kk,nama,status,no,jk));gayaTabel(tabel);
            tabel.setOnMouseClicked(e->{if(e.getClickCount()==1){Jemaat j=tabel.getSelectionModel().getSelectedItem();if(j!=null)bukaDetailJemaat(j);}});
  Button kembali=tombol("← Kembali ke Data Rayon",false);kembali.setOnAction(e->tampilkanRayon());
Button editPengurus=tombol("Edit Rayon / Pilih Pengurus",true);
editPengurus.setOnAction(e->formRayon(data,()->bukaDetailRayon(data)));
areaKonten.getChildren().addAll(pengurus,total,tabel,new HBox(8,kembali,editPengurus));VBox.setVgrow(tabel,Priority.ALWAYS);
            }
        catch(Exception ex){pesanError("Gagal membuka detail rayon",ex);}
    }

    private void bukaDetailJemaat(Jemaat j) {
        Dialog<Void> d=new Dialog<>();d.setTitle("Detail Jemaat");d.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        GridPane g=formGrid();g.setPadding(new Insets(20));
        String[][] rows={{"NIK",kosong(j.getNik())},{"Nama Lengkap",kosong(j.getNamaJemaat())},{"Jenis Kelamin",kosong(j.getJenisKelamin())},
            {"Tempat, Tanggal Lahir",kosong(j.getTempatLahir())+", "+(j.getTanggalLahir()==null?"-":j.getTanggalLahir().toString())},
            {"Status Perkawinan",kosong(j.getStatusPerkawinan())},{"Pendidikan",kosong(j.getPendidikan())},{"Pekerjaan",kosong(j.getPekerjaan())},
            {"Nomor HP",kosong(j.getNoHp())},{"Nomor KK",kosong(j.getNoKK())},{"Kepala Keluarga",kosong(j.getKepalaKeluarga())},
            {"Hubungan Keluarga",kosong(j.getStatusDalamKeluarga())},{"Alamat",kosong(j.getAlamat())},{"Asal Rayon",kosong(j.getNamaRayon())}};
        for(int i=0;i<rows.length;i++){Label k=new Label(rows[i][0]);k.setStyle("-fx-font-weight:bold;-fx-text-fill:#53657c;");Label v=new Label(rows[i][1]);v.setWrapText(true);g.addRow(i,k,v);}
        d.getDialogPane().setContent(g);d.showAndWait();
    }

    private void tampilkanLaporan() {
        siapkanKonten("Laporan","Ringkasan data jemaat, keluarga, dan wilayah pelayanan.");
        try {
            int j=service.total(), k=keluargaDAO.total(), r=rayonDAO.total();
            HBox cards=new HBox(14,kartuStatistik("Total Jemaat",String.valueOf(j),"Seluruh jemaat terdaftar"),
                kartuStatistik("Total Keluarga",String.valueOf(k),"Seluruh keluarga terdaftar"),
                kartuStatistik("Total Rayon",String.valueOf(r),"Seluruh rayon"));
            Label info=new Label("Laporan ini mengambil data langsung dari database SISJEM.");
            info.setStyle("-fx-text-fill:#718096;-fx-font-size:12px;");
            Button refresh=tombol("Perbarui Laporan",true);
            refresh.setOnAction(e->tampilkanLaporan());
            areaKonten.getChildren().addAll(cards,info,refresh);
        }catch(Exception ex){pesanError("Gagal membuat laporan",ex);}
    }

    private void formRayon(Rayon lama, Runnable onSukses) {
        try {
            Dialog<Rayon> d=new Dialog<>();d.setTitle(lama==null?"Tambah Rayon":"Edit Rayon");
            ButtonType simpan=new ButtonType("Simpan",ButtonBar.ButtonData.OK_DONE);d.getDialogPane().getButtonTypes().addAll(simpan,ButtonType.CANCEL);
            TextField nama=new TextField(lama==null?"":lama.getNamaRayon());nama.setPromptText("Contoh: Rayon 1");
            TextArea ket=new TextArea(lama==null?"":kosong(lama.getKeterangan()));ket.setPromptText("Keterangan (opsional)");ket.setPrefRowCount(2);
            List<Jemaat> semuaJemaat=service.semua();
            ComboBox<Jemaat> koor=new ComboBox<>(),sek=new ComboBox<>(),bend=new ComboBox<>();
            koor.setMaxWidth(Double.MAX_VALUE);sek.setMaxWidth(Double.MAX_VALUE);bend.setMaxWidth(Double.MAX_VALUE);
            Label info=new Label("Pengurus dipilih dari jemaat yang sudah terdaftar pada rayon ini. Pilih rayon dan simpan data keluarga/jemaat terlebih dahulu.");info.setWrapText(true);
            // Pada edit, pilihan pengurus dibatasi ke anggota rayon yang sedang diedit.
          java.util.function.Function<Jemaat,String> labelJemaat=j->j.getNamaJemaat()+" (KK "+kosong(j.getKepalaKeluarga())+")";
List<Jemaat> pilihan=lama==null?List.of():semuaJemaat.stream().filter(j->lama.getNamaRayon().equals(j.getNamaRayon())).toList();
for(ComboBox<Jemaat> c:List.of(koor,sek,bend))
    ComboBoxPencarian.pasang(c,FXCollections.observableArrayList(pilihan),labelJemaat);
if(lama!=null){
    pilihan.stream().filter(j->java.util.Objects.equals(j.getIdJemaat(),lama.getIdKoordinator())).findFirst().ifPresent(koor::setValue);
    pilihan.stream().filter(j->java.util.Objects.equals(j.getIdJemaat(),lama.getIdSekretaris())).findFirst().ifPresent(sek::setValue);
    pilihan.stream().filter(j->java.util.Objects.equals(j.getIdJemaat(),lama.getIdBendahara())).findFirst().ifPresent(bend::setValue);
}else {koor.setItems(FXCollections.observableArrayList());sek.setItems(FXCollections.observableArrayList());bend.setItems(FXCollections.observableArrayList());}
            koor.setPromptText("Pilih koordinator");sek.setPromptText("Pilih sekretaris");bend.setPromptText("Pilih bendahara");
            GridPane g=formGrid();g.addRow(0,new Label("Nama Rayon"),nama);g.addRow(1,new Label("Keterangan"),ket);
            g.addRow(2,new Label("Koordinator"),koor);g.addRow(3,new Label("Sekretaris"),sek);g.addRow(4,new Label("Bendahara"),bend);g.add(info,0,5,2,1);d.getDialogPane().setContent(g);
            Button b=(Button)d.getDialogPane().lookupButton(simpan);
            b.addEventFilter(ActionEvent.ACTION,e->{if(nama.getText().isBlank()){pesan("Validasi","Nama rayon wajib diisi.");e.consume();return;}
                if(lama!=null){String n=nama.getText().trim();if(!n.equals(lama.getNamaRayon())){boolean ada=semuaJemaat.stream().anyMatch(j->n.equalsIgnoreCase(j.getNamaRayon()));if(ada){pesan("Validasi","Nama rayon tidak dapat diubah karena sudah digunakan oleh keluarga dan jemaat.");e.consume();return;}}}
                java.util.Set<Integer> ids=new java.util.HashSet<>();for(Jemaat j:new Jemaat[]{koor.getValue(),sek.getValue(),bend.getValue()})if(j!=null&&!ids.add(j.getIdJemaat())){pesan("Validasi","Satu jemaat tidak boleh mengisi lebih dari satu jabatan dalam rayon yang sama.");e.consume();return;}
            });
            d.setResultConverter(bt->{if(bt!=simpan)return null;Rayon x=new Rayon(lama==null?0:lama.getIdRayon(),nama.getText().trim(),ket.getText().trim());
                x.setIdKoordinator(koor.getValue()==null?null:koor.getValue().getIdJemaat());x.setIdSekretaris(sek.getValue()==null?null:sek.getValue().getIdJemaat());x.setIdBendahara(bend.getValue()==null?null:bend.getValue().getIdJemaat());return x;});
            d.showAndWait().ifPresent(x->{try{rayonDAO.simpan(x);muatRayon();
                if (onSukses != null){onSukses.run();}pesan("Berhasil","Data rayon dan pengurus berhasil disimpan.");}catch(Exception ex){pesanError("Gagal menyimpan rayon",ex);}});
        } catch(Exception ex){pesanError("Gagal membuka form rayon",ex);}
    }

    private void formKeluarga(Keluarga lama) {
        try {
            List<Rayon> daftar=rayonDAO.semua();
            if(daftar.isEmpty()){pesan("Data Rayon Kosong","Tambahkan data rayon terlebih dahulu.");return;}
            Dialog<Keluarga> d=new Dialog<>();d.setTitle(lama==null?"Tambah Keluarga":"Edit Keluarga");
            ButtonType simpan=new ButtonType("Simpan",ButtonBar.ButtonData.OK_DONE);
            d.getDialogPane().getButtonTypes().addAll(simpan,ButtonType.CANCEL);
            TextField no=new TextField(lama==null?"":kosong(lama.getNoKK()));no.setPromptText("Nomor Kartu Keluarga");
            TextField kepala=new TextField(lama==null?"":kosong(lama.getKepalaKeluarga()));
            TextArea alamat=new TextArea(lama==null?"":kosong(lama.getAlamat()));alamat.setPrefRowCount(3);
            ComboBox<Rayon> rayon=new ComboBox<>(FXCollections.observableArrayList(daftar));rayon.setMaxWidth(Double.MAX_VALUE);
            if(lama!=null)daftar.stream().filter(x->x.getIdRayon()==lama.getIdRayon()).findFirst().ifPresent(rayon::setValue);
            else rayon.setValue(daftar.get(0));
            GridPane g=formGrid();g.addRow(0,new Label("Nomor KK"),no);g.addRow(1,new Label("Kepala Keluarga"),kepala);
            g.addRow(2,new Label("Alamat"),alamat);g.addRow(3,new Label("Rayon"),rayon);d.getDialogPane().setContent(g);
            Button b=(Button)d.getDialogPane().lookupButton(simpan);
            b.addEventFilter(ActionEvent.ACTION,e->{if(kepala.getText().isBlank()||rayon.getValue()==null){pesan("Validasi","Kepala keluarga dan rayon wajib diisi.");e.consume();}});
            d.setResultConverter(bt->{if(bt!=simpan)return null;Rayon r=rayon.getValue();return new Keluarga(lama==null?0:lama.getIdKeluarga(),no.getText().trim(),kepala.getText().trim(),alamat.getText().trim(),r.getIdRayon(),r.getNamaRayon());});
            d.showAndWait().ifPresent(x->{try{keluargaDAO.simpan(x);muatKeluarga();pesan("Berhasil","Data keluarga berhasil disimpan.");}catch(Exception ex){pesanError("Gagal menyimpan keluarga",ex);}});
        }catch(Exception ex){pesanError("Gagal membuka form keluarga",ex);}
    }

    private void formJemaat(Jemaat lama) {
        try {
            List<Keluarga> daftarKeluarga=keluargaDAO.semua();
            if(daftarKeluarga.isEmpty()){pesan("Data Keluarga Kosong","Tambahkan data keluarga dan tentukan rayonnya terlebih dahulu sebelum menambahkan jemaat.");return;}
            Dialog<Jemaat> d=new Dialog<>();d.setTitle(lama==null?"Tambah Jemaat":"Edit Jemaat");
            ButtonType simpan=new ButtonType("Simpan",ButtonBar.ButtonData.OK_DONE);d.getDialogPane().getButtonTypes().addAll(simpan,ButtonType.CANCEL);
            TextField nik=new TextField(lama==null?"":kosong(lama.getNik()));TextField nama=new TextField(lama==null?"":kosong(lama.getNamaJemaat()));
            ComboBox<String> jk=new ComboBox<>(FXCollections.observableArrayList("Laki-laki","Perempuan"));
            TextField tempat=new TextField(lama==null?"":kosong(lama.getTempatLahir()));DatePicker tanggal=new DatePicker(lama==null?null:lama.getTanggalLahir());
            ComboBox<String> status=new ComboBox<>(FXCollections.observableArrayList("Belum Menikah","Menikah","Cerai Hidup","Cerai Mati"));
            TextField pendidikan=new TextField(lama==null?"":kosong(lama.getPendidikan()));TextField pekerjaan=new TextField(lama==null?"":kosong(lama.getPekerjaan()));TextField hp=new TextField(lama==null?"":kosong(lama.getNoHp()));
            ComboBox<Keluarga> keluarga=new ComboBox<>();keluarga.setMaxWidth(Double.MAX_VALUE);
            ComboBoxPencarian.pasang(keluarga,FXCollections.observableArrayList(daftarKeluarga),Keluarga::toString);
            keluarga.setPromptText("Ketik untuk mencari keluarga / rayon");
            if(lama!=null)daftarKeluarga.stream().filter(k->java.util.Objects.equals(k.getIdKeluarga(),lama.getIdKeluarga())).findFirst().ifPresent(keluarga::setValue);
            if(lama!=null){jk.setValue(lama.getJenisKelamin());status.setValue(lama.getStatusPerkawinan());}
            Label asalRayon=new Label(lama==null?"Rayon akan mengikuti keluarga yang dipilih.":"Asal rayon: "+kosong(lama.getNamaRayon()));
            keluarga.setOnAction(e->{Keluarga k=keluarga.getValue();asalRayon.setText(k==null?"Pilih keluarga terlebih dahulu.":"Asal rayon: "+k.getNamaRayon());});
            GridPane g=formGrid();String[] labels={"NIK (16 angka)","Nama lengkap","Jenis kelamin","Tempat lahir","Tanggal lahir","Status perkawinan","Pendidikan","Pekerjaan","No. HP","Keluarga / Asal Rayon"};
            Control[] controls={nik,nama,jk,tempat,tanggal,status,pendidikan,pekerjaan,hp,keluarga};
            for(int i=0;i<labels.length;i++){if(controls[i] instanceof Region r)r.setPrefWidth(270);g.addRow(i,new Label(labels[i]),controls[i]);}
            g.add(asalRayon,1,10);d.getDialogPane().setContent(g);
            Supplier<Jemaat> buat=()->{Jemaat x=new Jemaat();if(lama!=null)x.setIdJemaat(lama.getIdJemaat());
                x.setIdKeluarga(keluarga.getValue()==null?null:keluarga.getValue().getIdKeluarga());x.setNik(nik.getText());x.setNamaJemaat(nama.getText());x.setJenisKelamin(jk.getValue());x.setTempatLahir(tempat.getText());
                x.setTanggalLahir(tanggal.getValue());x.setStatusPerkawinan(status.getValue());x.setPendidikan(pendidikan.getText());x.setPekerjaan(pekerjaan.getText());x.setNoHp(hp.getText());return x;};
            Button b=(Button)d.getDialogPane().lookupButton(simpan);b.addEventFilter(ActionEvent.ACTION,e->{try{service.validasi(buat.get());if(keluarga.getValue()==null)throw new IllegalArgumentException("Keluarga / asal rayon wajib dipilih.");}catch(IllegalArgumentException ex){pesan("Data belum valid",ex.getMessage());e.consume();}});
            d.setResultConverter(bt->bt==simpan?buat.get():null);
            d.showAndWait().ifPresent(x->{try{if(lama==null)service.tambah(x);else service.ubah(x);muatJemaat();pesan("Berhasil","Data jemaat berhasil disimpan.");}catch(Exception ex){pesanError("Gagal menyimpan jemaat",ex);}});
        }catch(Exception ex){pesanError("Gagal membuka form jemaat",ex);}
    }

    private void hapusJemaat(){Jemaat x=tabelJemaat.getSelectionModel().getSelectedItem();if(x==null){pesan("Pilih Data","Pilih jemaat yang akan dihapus.");return;}
        konfirmasi("Hapus jemaat "+x.getNamaJemaat()+"?",()->{try{service.hapus(x.getIdJemaat());muatJemaat();}catch(Exception ex){pesanError("Gagal menghapus",ex);}});}
    private void hapusKeluarga(){Keluarga x=tabelKeluarga.getSelectionModel().getSelectedItem();if(x==null){pesan("Pilih Data","Pilih keluarga yang akan dihapus.");return;}
        konfirmasi("Hapus keluarga "+x.getKepalaKeluarga()+"?",()->{try{keluargaDAO.hapus(x.getIdKeluarga());muatKeluarga();}catch(Exception ex){pesanError("Gagal menghapus keluarga","Pastikan tidak ada kendala relasi data.\n"+ex.getMessage());}});}
    private void hapusRayon(){Rayon x=tabelRayon.getSelectionModel().getSelectedItem();if(x==null){pesan("Pilih Data","Pilih rayon yang akan dihapus.");return;}
        konfirmasi("Hapus "+x.getNamaRayon()+"?",()->{try{rayonDAO.hapus(x.getIdRayon());muatRayon();}catch(Exception ex){pesanError("Gagal menghapus rayon","Rayon mungkin masih digunakan oleh data keluarga atau akun admin.\n"+ex.getMessage());}});}

    private void muatJemaat(){try{tabelJemaat.setItems(FXCollections.observableArrayList(service.semua()));}catch(Exception ex){pesanError("Gagal memuat jemaat",ex);}}
    private void muatKeluarga(){try{tabelKeluarga.setItems(FXCollections.observableArrayList(keluargaDAO.semua()));}catch(Exception ex){pesanError("Gagal memuat keluarga",ex);}}
    private void muatRayon(){try{tabelRayon.setItems(FXCollections.observableArrayList(rayonDAO.semua()));}catch(Exception ex){pesanError("Gagal memuat rayon",ex);}}

    private GridPane formGrid(){GridPane g=new GridPane();g.setHgap(12);g.setVgap(10);g.setPadding(new Insets(16));ColumnConstraints c1=new ColumnConstraints();c1.setMinWidth(115);ColumnConstraints c2=new ColumnConstraints();c2.setHgrow(Priority.ALWAYS);g.getColumnConstraints().addAll(c1,c2);return g;}
    private Button tombol(String text,boolean utama){Button b=new Button(text);b.setStyle(utama?BTN:LIGHT_BTN);return b;}
    private void gayaTabel(TableView<?> t){t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);t.setPlaceholder(new Label("Belum ada data untuk ditampilkan."));t.setStyle("-fx-background-color:white;-fx-border-color:#e5ebf3;-fx-border-radius:8;-fx-background-radius:8;");}
    private TableColumn<Jemaat,String> kolomJ(String nama,java.util.function.Function<Jemaat,String> f){TableColumn<Jemaat,String> c=new TableColumn<>(nama);c.setCellValueFactory(d->new SimpleStringProperty(f.apply(d.getValue())));return c;}
    private TableColumn<Keluarga,String> kolomK(String nama,java.util.function.Function<Keluarga,String> f){TableColumn<Keluarga,String> c=new TableColumn<>(nama);c.setCellValueFactory(d->new SimpleStringProperty(f.apply(d.getValue())));return c;}
    private TableColumn<Rayon,String> kolomR(String nama,java.util.function.Function<Rayon,String> f){TableColumn<Rayon,String> c=new TableColumn<>(nama);c.setCellValueFactory(d->new SimpleStringProperty(f.apply(d.getValue())));return c;}
    private String kosong(String s){return s==null||s.isBlank()?"-":s;}
    private void pesan(String judul,String isi){Alert a=new Alert(Alert.AlertType.INFORMATION);a.setTitle(judul);a.setHeaderText(null);a.setContentText(isi);a.showAndWait();}
    private void pesanError(String judul,Exception ex){pesanError(judul,ex.getMessage());}
    private void pesanError(String judul,String isi){Alert a=new Alert(Alert.AlertType.ERROR);a.setTitle(judul);a.setHeaderText(judul);a.setContentText(isi==null?"Terjadi kesalahan.":isi);a.showAndWait();}
    private void konfirmasi(String isi,Runnable ya){Alert a=new Alert(Alert.AlertType.CONFIRMATION,isi,ButtonType.YES,ButtonType.NO);a.setHeaderText("Konfirmasi");a.showAndWait().ifPresent(b->{if(b==ButtonType.YES)ya.run();});}
}
