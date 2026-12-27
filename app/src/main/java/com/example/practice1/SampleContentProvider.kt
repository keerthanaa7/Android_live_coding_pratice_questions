/**
 * ContentProvider Demo
 * Test via ADB:
 * adb shell content query --uri content://com.example.practice1.provider/items
 */
package com.example.practice1

import android.content.ContentProvider
import android.content.ContentValues
import android.content.UriMatcher
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import android.util.Log

class SampleContentProvider : ContentProvider() {
    companion object {
        private const val TAG = "SampleContentProvider"
        const val AUTHORITY = "com.example.practice1.provider"
        val CONTENT_URI: Uri = Uri.parse("content://$AUTHORITY/items")

        private const val ITEMS = 1
        private val uriMatcher = UriMatcher(UriMatcher.NO_MATCH).apply {
            addURI(AUTHORITY, "items", ITEMS)
        }
    }

    override fun onCreate(): Boolean {
        Log.d(TAG, "ContentProvider onCreate()")
        return true
    }

    override fun query(
        uri: Uri,
        projection: Array<String>?,
        selection: String?,
        selectionArgs: Array<String>?,
        sortOrder: String?
    ): Cursor? {
        Log.d(TAG, "ContentProvider query() received URI: $uri")
        return when (uriMatcher.match(uri)) {
            ITEMS -> {
                // Return dummy structured data (MatrixCursor)
                val cursor = MatrixCursor(arrayOf("_id", "title"))
                cursor.addRow(arrayOf<Any>(1, "Item from SampleContentProvider"))
                cursor.addRow(arrayOf<Any>(2, "Another Shared Item"))
                cursor.setNotificationUri(context?.contentResolver, uri)
                cursor
            }
            else -> throw IllegalArgumentException("Unknown URI: $uri")
        }
    }

    override fun getType(uri: Uri): String? {
        return when (uriMatcher.match(uri)) {
            ITEMS -> "vnd.android.cursor.dir/vnd.$AUTHORITY.items"
            else -> null
        }
    }

    override fun insert(uri: Uri, values: ContentValues?): Uri? {
        Log.d(TAG, "ContentProvider insert() not supported in this demo")
        return null
    }

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<String>?): Int {
        Log.d(TAG, "ContentProvider delete() not supported in this demo")
        return 0
    }

    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<String>?
    ): Int {
        Log.d(TAG, "ContentProvider update() not supported in this demo")
        return 0
    }
}
