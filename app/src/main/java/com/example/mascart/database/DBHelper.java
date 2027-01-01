package com.example.mascart.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteConstraintException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

import com.example.mascart.models.CategoryModel;
import com.example.mascart.models.Product;
import com.example.mascart.models.SubCategory;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DBHelper extends SQLiteOpenHelper {
    private static volatile DBHelper instance;
    public static final String DATABASE_NAME="mascart.db";
    public static final int DATABASE_VERSION = 4;
    public static String TABLE_USER = "USERS";
    public static String USER_COLUMN_ID = "USER_ID";
    public static String USER_COLUMN_NAME = "USER_NAME";
    public static String USER_COLUMN_EMAIL = "USER_EMAIL";
    public static String USER_COLUMN_CONTACT = "USER_CONTACT";
    public static String USER_COLUMN_PASSWORD = "USER_PASSWORD";


    // Product Columns
    public static final String TABLE_PRODUCT = "PRODUCT";
    public static final String COL_PRODUCT_ID = "PRODUCT_ID";
    public static final String COL_PRODUCT_NAME = "PRODUCT_NAME";
    public static final String COL_PRODUCT_IMAGE = "PRODUCT_IMAGE";
    public static final String COL_PRODUCT_DESC = "PRODUCT_DESC";
    public static final String COL_ORIGINAL_PRICE = "ORIGINAL_PRICE";
    public static final String COL_DISCOUNT_PRICE = "DISCOUNT_PRICE";


    // Wishlist Table
    public static final String TABLE_WISHLIST = "WISHLIST";
    public static final String COL_WISHLIST_ID = "WISHLIST_ID";


    //Category Table;
    public static final String TABLE_CATEGORY="CATEGORY";
    public static final String COL_CATEGORY_ID="CATEGORY_ID";
    public static final String COL_CATEGORY_NAME="CATEGORY_NAME";
    public static final String COL_CATEGORY_IMAGE="CATEGORY_IMAGE";


    //SubCategory Table
    public static final String TABLE_SUB_CATEGORY="SUBCATEGORY";
    public static final String COL_SUB_CATEGORY_ID = "SUB_CATEGORY_ID";
    public static final String COL_SUB_CATEGORY_NAME = "SUB_CATEGORY_NAME";
    public static final String COL_SUB_CATEGORY_IMAGE = "SUB_CATEGORY_IMAGE";




    private DBHelper(Context context) {
        super(context.getApplicationContext(), DATABASE_NAME, null, DATABASE_VERSION);
    }
    public static DBHelper getInstance(Context context){
        if (instance==null){
            synchronized (DBHelper.class){
                if (instance==null){
                    instance=new DBHelper(context.getApplicationContext());
                }
            }
        }
        return instance;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createUserTable = "CREATE TABLE IF NOT EXISTS " + TABLE_USER + "(" +
                USER_COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                USER_COLUMN_NAME + " TEXT NOT NULL, " +
                USER_COLUMN_EMAIL + " TEXT NOT NULL UNIQUE COLLATE NOCASE, " +
                USER_COLUMN_CONTACT + " TEXT UNIQUE, " +
                USER_COLUMN_PASSWORD + " TEXT NOT NULL)";
        String createProductTable = "CREATE TABLE IF NOT EXISTS " + TABLE_PRODUCT + " (" +
                COL_PRODUCT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_PRODUCT_NAME + " TEXT NOT NULL UNIQUE, " +
                COL_PRODUCT_IMAGE + " INTEGER NOT NULL, " +
                COL_PRODUCT_DESC + " TEXT, " +
                COL_ORIGINAL_PRICE + " INTEGER NOT NULL, " +
                COL_DISCOUNT_PRICE + " INTEGER NOT NULL, " +
                COL_SUB_CATEGORY_ID + " INTEGER NOT NULL)";
        String createWishlistTable = "CREATE TABLE IF NOT EXISTS " + TABLE_WISHLIST + " (" +
                COL_WISHLIST_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_PRODUCT_ID + " INTEGER NOT NULL, " +
                USER_COLUMN_ID + " INTEGER NOT NULL)";
        String createCategory= "CREATE TABLE IF NOT EXISTS " + TABLE_CATEGORY + " (" +
                COL_CATEGORY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_CATEGORY_NAME + " TEXT NOT NULL UNIQUE, " +
                COL_CATEGORY_IMAGE + " INTEGER NOT NULL)";
        String createSubCategory= "CREATE TABLE IF NOT EXISTS " + TABLE_SUB_CATEGORY + " (" +
                COL_SUB_CATEGORY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_SUB_CATEGORY_NAME + " TEXT NOT NULL UNIQUE, " +
                COL_SUB_CATEGORY_IMAGE + " INTEGER NOT NULL, " +
                COL_CATEGORY_ID + " INTEGER NOT NULL)";


        db.execSQL(createUserTable);
        db.execSQL(createProductTable);
        db.execSQL(createWishlistTable);
        db.execSQL(createCategory);
        db.execSQL(createSubCategory);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_WISHLIST);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PRODUCT);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USER);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CATEGORY);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SUB_CATEGORY);
        onCreate(db);
    }
    public boolean isContactExist(String contact){
        SQLiteDatabase db = this.getReadableDatabase();
        try (Cursor cursor = db.query(
                TABLE_USER,
                new String[]{USER_COLUMN_ID},
                USER_COLUMN_CONTACT + " = ?",
                new String[]{contact},
                null,
                null,
                null
        )) {
            return cursor.moveToFirst();
        }

    }
    public boolean isEmailExists(String email) {

        SQLiteDatabase db = this.getReadableDatabase();

        try (Cursor cursor = db.query(
                TABLE_USER,
                new String[]{USER_COLUMN_ID},
                USER_COLUMN_EMAIL + " = ?",
                new String[]{email},
                null,
                null,
                null
        )) {

            return cursor.moveToFirst();
        }
    }

    public boolean isContactExistForOtherUser(String contact, int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        try (Cursor cursor = db.query(
                TABLE_USER,
                new String[]{USER_COLUMN_ID},
                USER_COLUMN_CONTACT + " = ? AND " + USER_COLUMN_ID + " != ?",
                new String[]{contact, String.valueOf(userId)},
                null,
                null,
                null
        )) {
            return cursor.moveToFirst();
        }
    }

    public boolean isEmailExistsForOtherUser(String email, int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        try (Cursor cursor = db.query(
                TABLE_USER,
                new String[]{USER_COLUMN_ID},
                USER_COLUMN_EMAIL + " = ? AND " + USER_COLUMN_ID + " != ?",
                new String[]{email, String.valueOf(userId)},
                null,
                null,
                null
        )) {
            return cursor.moveToFirst();
        }
    }

    public boolean registerUser(String name, String email, String contact, String password) {
        SQLiteDatabase db=this.getWritableDatabase();
        ContentValues contentValues=new ContentValues();
        contentValues.put(USER_COLUMN_NAME,name);
        contentValues.put(USER_COLUMN_EMAIL,email);
        contentValues.put(USER_COLUMN_CONTACT,contact);
        contentValues.put(USER_COLUMN_PASSWORD,password);
        try {
            long rowId = db.insert(TABLE_USER, null, contentValues);
            return rowId != -1;
        } catch (SQLiteConstraintException e) {
            return false;
        }
    }

    public boolean updateUserProfile(int userId, String name, String email, String contact) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(USER_COLUMN_NAME, name);
        values.put(USER_COLUMN_EMAIL, email);
        values.put(USER_COLUMN_CONTACT, contact);
        try {
            int rows = db.update(TABLE_USER, values, USER_COLUMN_ID + " = ?", new String[]{String.valueOf(userId)});
            return rows > 0;
        } catch (SQLiteConstraintException e) {
            return false;
        }
    }
    public Cursor getUserByLogin(String email, String password) {

        SQLiteDatabase db = this.getReadableDatabase();

        return db.query(
                TABLE_USER,
                new String[]{
                        USER_COLUMN_ID,
                        USER_COLUMN_NAME,
                        USER_COLUMN_EMAIL,
                        USER_COLUMN_CONTACT
                },
                USER_COLUMN_EMAIL + " = ? AND " +
                        USER_COLUMN_PASSWORD + " = ?",
                new String[]{email, password},
                null,
                null,
                null
        );
    }
    public boolean updatePassword(String email, String password) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(USER_COLUMN_PASSWORD, password);

        int rows = db.update(
                TABLE_USER,
                values,
                USER_COLUMN_EMAIL + " = ?",
                new String[]{email}
        );

        return rows > 0;
    }
    public void seedDefaultProducts(List<Product> defaultProducts){
        if (defaultProducts == null || defaultProducts.isEmpty()) return;

        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        try {
            for (Product product : defaultProducts) {
                ContentValues values = new ContentValues();
                values.put(COL_PRODUCT_NAME, product.getProduct_name());
                values.put(COL_PRODUCT_IMAGE, product.getProduct_image());
                values.put(COL_PRODUCT_DESC, product.getProduct_desc());
                values.put(COL_ORIGINAL_PRICE, product.getOriginalPrice());
                values.put(COL_DISCOUNT_PRICE, product.getDiscountPrice());
                values.put(COL_SUB_CATEGORY_ID, product.getSubcategory_id());

                db.insertWithOnConflict(TABLE_PRODUCT, null, values, SQLiteDatabase.CONFLICT_IGNORE);
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }
    public ArrayList<Product> getAllProducts() {
        ArrayList<Product> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;

        try {
            cursor = db.rawQuery("SELECT * FROM " + TABLE_PRODUCT, null);
            while (cursor.moveToNext()) {
                list.add(mapCursorToProduct(cursor));
            }
        } finally {
            if (cursor != null) cursor.close();
        }
        return list;
    }
    public ArrayList<Product> getAllProductsBySubCategoryID(int subcategoryID) {
        ArrayList<Product> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;

        try {
            cursor = db.rawQuery("SELECT * FROM " + TABLE_PRODUCT +" WHERE "+ COL_SUB_CATEGORY_ID+"="+subcategoryID, null);
            while (cursor.moveToNext()) {
                list.add(mapCursorToProduct(cursor));
            }
        } finally {
            if (cursor != null) cursor.close();
        }
        return list;
    }

    private Product mapCursorToProduct(Cursor cursor) {
        // 1. Create an empty Product object
        Product product = new Product();

        // 2. Read each column from the current SQLite row and store it in the Product
        product.setProduct_id(cursor.getInt(cursor.getColumnIndexOrThrow(COL_PRODUCT_ID)));
        product.setProduct_name(cursor.getString(cursor.getColumnIndexOrThrow(COL_PRODUCT_NAME)));
        product.setProduct_image(cursor.getInt(cursor.getColumnIndexOrThrow(COL_PRODUCT_IMAGE)));
        product.setProduct_desc(cursor.getString(cursor.getColumnIndexOrThrow(COL_PRODUCT_DESC)));
        product.setOriginalPrice(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ORIGINAL_PRICE)));
        product.setDiscountPrice(cursor.getInt(cursor.getColumnIndexOrThrow(COL_DISCOUNT_PRICE)));
        product.setSubcategory_id(cursor.getInt(cursor.getColumnIndexOrThrow(COL_SUB_CATEGORY_ID)));

        // 3. Return the filled Product object
        return product;
    }

    public Product getProductById(int productId) {
        SQLiteDatabase db = this.getReadableDatabase();
        try (Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_PRODUCT + " WHERE " + COL_PRODUCT_ID + " = ?",
                new String[]{String.valueOf(productId)}
        )) {
            if (cursor.moveToFirst()) {
                return mapCursorToProduct(cursor);
            }
        }
        return null;
    }

    // =========================================================================
    // WISHLIST OPERATIONS
    // =========================================================================

    public boolean toggleWishlist(int userId, int productId) {
        if (isInWishlist(userId, productId)) {
            removeFromWishlist(userId, productId);
            return false;
        } else {
            SQLiteDatabase db = this.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put(USER_COLUMN_ID, userId);
            values.put(COL_PRODUCT_ID, productId);
            db.insertWithOnConflict(TABLE_WISHLIST, null, values, SQLiteDatabase.CONFLICT_IGNORE);
            return true;
        }
    }

    public boolean isInWishlist(int userId, int productId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.rawQuery(
                    "SELECT 1 FROM " + TABLE_WISHLIST + " WHERE " + USER_COLUMN_ID + " = ? AND " + COL_PRODUCT_ID + " = ?",
                    new String[]{String.valueOf(userId), String.valueOf(productId)}
            );
            return cursor.getCount() > 0;
        } finally {
            if (cursor != null) cursor.close();
        }
    }

    public int removeFromWishlist(int userId, int productId) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(
                TABLE_WISHLIST,
                USER_COLUMN_ID + " = ? AND " + COL_PRODUCT_ID + " = ?",
                new String[]{String.valueOf(userId), String.valueOf(productId)}
        );
    }

    public ArrayList<Product> getWishlistProducts(int userId) {
        ArrayList<Product> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;

        String query = "SELECT p.* FROM " + TABLE_PRODUCT + " p " +
                "INNER JOIN " + TABLE_WISHLIST + " w ON p." + COL_PRODUCT_ID + " = w." + COL_PRODUCT_ID + " " +
                "WHERE w." + USER_COLUMN_ID + " = ? " +
                "ORDER BY w." + COL_WISHLIST_ID + " DESC";

        try {
            cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});
            while (cursor.moveToNext()) {
                list.add(mapCursorToProduct(cursor));
            }
        } finally {
            if (cursor != null) cursor.close();
        }
        return list;
    }


    //category

    public void seedDefaultCategory(List<CategoryModel> defaultCategory){
        if (defaultCategory.isEmpty()) return;
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        try {
            for (CategoryModel category:defaultCategory){
                ContentValues contentValues=new ContentValues();
                contentValues.put(COL_CATEGORY_NAME,category.getName());
                contentValues.put(COL_CATEGORY_IMAGE,category.getImage());
                db.insertWithOnConflict(TABLE_CATEGORY,null,contentValues,SQLiteDatabase.CONFLICT_IGNORE);
            }
            db.setTransactionSuccessful();
        }finally {
            db.endTransaction();
        }


    }

    public ArrayList<CategoryModel> getAllCategory(){
        ArrayList<CategoryModel> categoryModels=new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        try{
            cursor=db.rawQuery("SELECT * FROM "+TABLE_CATEGORY,null);
           while (cursor.moveToNext()){
                categoryModels.add(mapCursorToCategory(cursor));
           }
        }finally {
            if (cursor != null) cursor.close();
        }
        return categoryModels;
    }
    private CategoryModel mapCursorToCategory(Cursor cursor){
        CategoryModel categoryModel=new CategoryModel();
        categoryModel.setId(cursor.getInt(0));
        categoryModel.setName(cursor.getString(1));
        categoryModel.setImage(cursor.getInt(2));
        return  categoryModel;
    }
    public void seedDefaultSubCategory(List<SubCategory> defaultSubCategory){
        if (defaultSubCategory.isEmpty()) return;
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        try{
            for (SubCategory subCategory:defaultSubCategory){
                ContentValues contentValues=new ContentValues();
                contentValues.put(COL_SUB_CATEGORY_NAME,subCategory.getSUB_CATEGORY_NAME());
                contentValues.put(COL_SUB_CATEGORY_IMAGE,subCategory.getSUB_CATEGORY_IMAGE());
                contentValues.put(COL_CATEGORY_ID,subCategory.getCATEGORY_ID());
                db.insertWithOnConflict(TABLE_SUB_CATEGORY,null,contentValues,SQLiteDatabase.CONFLICT_IGNORE);
            }
            db.setTransactionSuccessful();
        }finally {
            db.endTransaction();
        }
    }

    public ArrayList<SubCategory> getAllSubCategory() {
        ArrayList<SubCategory> subCategoryModels = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.rawQuery("SELECT * FROM " + TABLE_SUB_CATEGORY, null);
            while (cursor.moveToNext()) {
                subCategoryModels.add(mapCursorToSubcategory(cursor));
            }
        } finally {
            if (cursor != null) cursor.close();
        }
        return subCategoryModels;
    }

    public ArrayList<SubCategory> getAllSubCategoryByCategoryID(int categoryID) {
        ArrayList<SubCategory> subCategoryModels = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.rawQuery("SELECT * FROM " + TABLE_SUB_CATEGORY + " WHERE " + COL_CATEGORY_ID + " = ?", new String[]{String.valueOf(categoryID)});
            while (cursor.moveToNext()) {
                subCategoryModels.add(mapCursorToSubcategory(cursor));
            }
        } finally {
            if (cursor != null) cursor.close();
        }
        return subCategoryModels;
    }

   private SubCategory mapCursorToSubcategory(Cursor cursor){
        SubCategory subCategory=new SubCategory();
        subCategory.setSUB_CATEGORY_ID(cursor.getInt(0));
        subCategory.setSUB_CATEGORY_NAME(cursor.getString(1));
        subCategory.setSUB_CATEGORY_IMAGE(cursor.getInt(2));
        subCategory.setCATEGORY_ID(cursor.getInt(3));

        return subCategory;
   }
}
