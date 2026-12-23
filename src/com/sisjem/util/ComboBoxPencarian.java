package com.sisjem.util;
import java.util.function.Function;
import javafx.application.Platform;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;

/**
 * Membuat ComboBox bisa dicari dengan mengetik.
 * Pencocokan sebagian teks, tidak peduli huruf besar/kecil.
 */
public final class ComboBoxPencarian<T> {
    private final ComboBox<T> combo;
    private final FilteredList<T> hasil;
    private final Function<T, String> label;
    private final TextField editor;

    private boolean sibuk;          // true saat kode ini sendiri yang mengubah combo
    private boolean nilaiDikosongkanCombo;
    private T terakhir;             // pilihan valid terakhir
    private String ketikan = "";    // teks terakhir yang diketik pengguna

    public static <T> void pasang(ComboBox<T> combo, ObservableList<T> semua, Function<T, String> label) {
        new ComboBoxPencarian<>(combo, semua, label);
    }

    private ComboBoxPencarian(ComboBox<T> combo, ObservableList<T> semua, Function<T, String> label) {
        this.combo = combo;
        this.label = label;
        this.hasil = new FilteredList<>(semua, t -> true);
        this.editor = combo.getEditor();

        combo.setEditable(true);
        combo.setItems(hasil);
        combo.setConverter(new StringConverter<T>() {
            @Override public String toString(T t) { return t == null ? "" : label.apply(t); }
            @Override public T fromString(String s) {
                if (s == null) return null;
                for (T t : semua) if (label.apply(t).equals(s)) return t;
                return null;
            }
        });

        combo.valueProperty().addListener((o, lama, baru) -> {
            if (sibuk) return;
            if (baru != null) {
                terakhir = baru;
                ketikan = "";
                Platform.runLater(() -> resetSaringan(baru));
            } else {
                nilaiDikosongkanCombo = true;
            }
        });

        editor.textProperty().addListener((o, lama, baru) -> {
            if (sibuk) return;
            if (nilaiDikosongkanCombo) {
                nilaiDikosongkanCombo = false;
                if (baru == null || baru.isEmpty()) return;
            }
            T v = combo.getValue();
            if (v != null && label.apply(v).equals(baru)) return;   // teks berasal dari pilihan
            ketikan = baru == null ? "" : baru;
            Platform.runLater(this::saring);
        });

        editor.focusedProperty().addListener((o, was, kini) -> {
            if (!kini) Platform.runLater(this::pulihkan);
        });
        editor.addEventHandler(ActionEvent.ACTION, e -> Platform.runLater(this::enter));
    }

    private void saring() {
        String teks = editor.getText() == null ? "" : editor.getText();
        int caret = editor.getCaretPosition();
        String kata = teks.trim().toLowerCase();
        sibuk = true;
        try {
            if (combo.getValue() != null) combo.setValue(null);     // mengetik = membatalkan pilihan lama
            hasil.setPredicate(t -> kata.isEmpty() || label.apply(t).toLowerCase().contains(kata));
            if (!teks.equals(editor.getText())) {
                editor.setText(teks);
                editor.positionCaret(Math.min(caret, teks.length()));
            }
        } finally { sibuk = false; }
        if (editor.isFocused() && !hasil.isEmpty() && !combo.isShowing()) combo.show();
    }

    private void resetSaringan(T pilihan) {
        sibuk = true;
        try {
            hasil.setPredicate(t -> true);
            if (pilihan != null && combo.getValue() != pilihan) combo.setValue(pilihan);
        } finally { sibuk = false; }
    }

    private void enter() {                       // Enter = pilih hasil teratas
        if (combo.getValue() == null && !ketikan.isBlank() && !hasil.isEmpty()) {
            combo.setValue(hasil.get(0));
            combo.hide();
        }
    }

    private void pulihkan() {                    // keluar dari kolom tanpa memilih
        if (combo.getValue() != null) return;
        if (ketikan.isBlank()) {                 // teks dihapus dengan sengaja
            terakhir = null;
            resetSaringan(null);
            return;
        }
        if (terakhir != null) {
            resetSaringan(terakhir);             // kembalikan pilihan sebelumnya
        } else {
            sibuk = true;
            try { editor.clear(); } finally { sibuk = false; }
            resetSaringan(null);
        }
        ketikan = "";
    }
}