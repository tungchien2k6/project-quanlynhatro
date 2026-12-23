package com.nhom8.quanlynhatro.data;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/**
 * Lớp quản lý việc tạo / mở CSDL SQLite.
 * Dùng mẫu Singleton để cả ứng dụng chỉ mở một kết nối CSDL duy nhất.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String TAG = "DatabaseHelper";

    /** Tệp dữ liệu mẫu đặt trong thư mục app/src/main/assets. */
    public static final String TEP_DU_LIEU_MAU = "du_lieu_mau.sql";

    private static DatabaseHelper instance;
    private final Context appContext;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DbContract.DB_NAME, null, DbContract.DB_VERSION);
        this.appContext = context;
    }

    /** Bật kiểm tra khóa ngoại (SQLite mặc định tắt) để ON DELETE CASCADE hoạt động. */
    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        for (String sql : DbContract.SQL_TAO_BANG) db.execSQL(sql);
        for (String sql : DbContract.SQL_TAO_CHI_MUC) db.execSQL(sql);
        napDuLieuMau(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Phiên bản đầu tiên: xóa và tạo lại. Bản sau nên viết lệnh ALTER TABLE để giữ dữ liệu.
        xoaTatCaBang(db);
        onCreate(db);
    }

    private void xoaTatCaBang(SQLiteDatabase db) {
        db.execSQL("DROP TABLE IF EXISTS " + DbContract.TB_HOA_DON);
        db.execSQL("DROP TABLE IF EXISTS " + DbContract.TB_PHONG_TRO);
        db.execSQL("DROP TABLE IF EXISTS " + DbContract.TB_KHU_TRO);
    }

    /**
     * Đọc tệp assets/du_lieu_mau.sql và thực thi từng câu lệnh INSERT.
     * Quy ước trong tệp: mỗi câu lệnh kết thúc bằng dấu ';' ở cuối dòng,
     * dòng bắt đầu bằng "--" là chú thích.
     */
    private void napDuLieuMau(SQLiteDatabase db) {
        try (InputStream is = appContext.getAssets().open(TEP_DU_LIEU_MAU);
             BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            StringBuilder cauLenh = new StringBuilder();
            String dong;
            while ((dong = reader.readLine()) != null) {
                String t = dong.trim();
                if (t.isEmpty() || t.startsWith("--")) continue;
                cauLenh.append(dong).append('\n');
                if (t.endsWith(";")) {
                    db.execSQL(cauLenh.toString());
                    cauLenh.setLength(0);
                }
            }
        } catch (IOException e) {
            Log.e(TAG, "Không đọc được tệp dữ liệu mẫu", e);
        }
    }

    /** Xóa toàn bộ dữ liệu hiện có rồi nạp lại dữ liệu mẫu (dùng khi demo). */
    public void khoiPhucDuLieuMau() {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            db.execSQL("DELETE FROM " + DbContract.TB_HOA_DON);
            db.execSQL("DELETE FROM " + DbContract.TB_PHONG_TRO);
            db.execSQL("DELETE FROM " + DbContract.TB_KHU_TRO);
            // Đặt lại bộ đếm AUTOINCREMENT để mã trong dữ liệu mẫu bắt đầu lại từ 1
            db.execSQL("DELETE FROM sqlite_sequence");
            napDuLieuMau(db);
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }
}
