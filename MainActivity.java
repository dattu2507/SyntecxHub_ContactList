package com.example.contactlistapp;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.os.Build;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.view.View;
import android.widget.ImageButton;
import android.widget.SearchView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {
    private static final int REQUEST_READ_CONTACTS = 42;

    private ContactAdapter adapter;
    private SearchView searchView;
    private TextView statusText;
    private TextView emptyText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        RecyclerView contactsRecyclerView = findViewById(R.id.contactsRecyclerView);
        ImageButton importButton = findViewById(R.id.importButton);
        searchView = findViewById(R.id.searchView);
        statusText = findViewById(R.id.statusText);
        emptyText = findViewById(R.id.emptyText);

        adapter = new ContactAdapter(this, contact -> ContactDetailActivity.open(MainActivity.this, contact), this::updateEmptyState);

        contactsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        contactsRecyclerView.setHasFixedSize(true);
        contactsRecyclerView.setAdapter(adapter);

        searchView.setIconifiedByDefault(false);
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                searchView.clearFocus();
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                adapter.filterByName(newText);
                return true;
            }
        });

        importButton.setOnClickListener(view -> loadDeviceContactsWithPermission());

        showSampleContacts();
    }

    private void showSampleContacts() {
        adapter.submitContacts(sampleContacts());
        showStatus(getString(R.string.sample_contacts_status));
    }

    @SuppressLint("ObsoleteSdkInt")
    private void loadDeviceContactsWithPermission() {
        if (hasContactsPermission()) {
            loadDeviceContacts();
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            requestPermissions(new String[]{Manifest.permission.READ_CONTACTS}, REQUEST_READ_CONTACTS);
        }
    }

    @SuppressLint("ObsoleteSdkInt")
    private boolean hasContactsPermission() {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.M
                || checkSelfPermission(Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED;
    }

    private void loadDeviceContacts() {
        List<Contact> contacts = queryDeviceContacts();
        if (contacts.isEmpty()) {
            showSampleContacts();
            Toast.makeText(this, R.string.no_device_contacts, Toast.LENGTH_SHORT).show();
            return;
        }

        searchView.setQuery("", false);
        adapter.submitContacts(contacts);
        showStatus(getString(R.string.imported_contacts_status, contacts.size()));
    }

    private List<Contact> queryDeviceContacts() {
        List<Contact> contacts = new ArrayList<>();
        String[] projection = new String[]{
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                ContactsContract.CommonDataKinds.Phone.NUMBER,
                ContactsContract.CommonDataKinds.Phone.PHOTO_URI
        };

        Cursor cursor = getContentResolver().query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                projection,
                null,
                null,
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " ASC"
        );

        if (cursor == null) {
            return contacts;
        }

        try {
            int nameIndex = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME);
            int phoneIndex = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.NUMBER);
            int photoIndex = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.PHOTO_URI);

            while (cursor.moveToNext()) {
                String name = cursor.getString(nameIndex);
                String phone = cursor.getString(phoneIndex);
                String photoUri = cursor.getString(photoIndex);
                if (name == null || name.trim().isEmpty()) {
                    name = getString(R.string.unknown_contact);
                }
                if (phone == null || phone.trim().isEmpty()) {
                    phone = getString(R.string.no_phone_number);
                }
                contacts.add(new Contact(
                        name,
                        phone,
                        "",
                        R.drawable.ic_person,
                        colorForName(name),
                        photoUri
                ));
            }
        } finally {
            cursor.close();
        }

        return contacts;
    }

    private void updateEmptyState() {
        emptyText.setVisibility(adapter.getItemCount() == 0 ? View.VISIBLE : View.GONE);
    }

    private void showStatus(String message) {
        statusText.setText(message);
        statusText.setVisibility(View.VISIBLE);
        updateEmptyState();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_READ_CONTACTS) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                loadDeviceContacts();
            } else {
                showStatus(getString(R.string.permission_denied_status));
            }
        }
    }

    private List<Contact> sampleContacts() {
        List<Contact> contacts = new ArrayList<>();
        contacts.add(new Contact("Aarav Mehta", "+91 98765 43210", "aarav@example.com", R.drawable.ic_person, 0xFF3D5A80, null));
        contacts.add(new Contact("Anika Rao", "+91 99887 77665", "anika@example.com", R.drawable.ic_person, 0xFFE07A5F, null));
        contacts.add(new Contact("Dev Shah", "+91 90909 12345", "dev@example.com", R.drawable.ic_person, 0xFF2A9D8F, null));
        contacts.add(new Contact("Isha Kapoor", "+91 93456 77889", "isha@example.com", R.drawable.ic_person, 0xFF8E7DBE, null));
        contacts.add(new Contact("Kabir Sinha", "+91 91234 56780", "kabir@example.com", R.drawable.ic_person, 0xFF457B9D, null));
        contacts.add(new Contact("Leah Thomas", "+1 415 555 0172", "leah@example.com", R.drawable.ic_person, 0xFFF4A261, null));
        contacts.add(new Contact("Maya Chen", "+1 212 555 0198", "maya@example.com", R.drawable.ic_person, 0xFF4D908E, null));
        contacts.add(new Contact("Nikhil Varma", "+91 95678 12340", "nikhil@example.com", R.drawable.ic_person, 0xFFB56576, null));
        contacts.add(new Contact("Priya Nair", "+91 94444 88990", "priya@example.com", R.drawable.ic_person, 0xFF577590, null));
        contacts.add(new Contact("Rohan Das", "+91 90000 45678", "rohan@example.com", R.drawable.ic_person, 0xFF6A994E, null));
        contacts.add(new Contact("Sara Williams", "+44 20 7946 0958", "sara@example.com", R.drawable.ic_person, 0xFFBC6C25, null));
        contacts.add(new Contact("Zoya Khan", "+91 98700 11223", "zoya@example.com", R.drawable.ic_person, 0xFF5E548E, null));
        return contacts;
    }

    private int colorForName(String name) {
        int[] colors = new int[]{
                0xFF3D5A80, 0xFFE07A5F, 0xFF2A9D8F, 0xFF8E7DBE,
                0xFF457B9D, 0xFFF4A261, 0xFF4D908E, 0xFFB56576
        };
        int index = (name.hashCode() & 0x7fffffff) % colors.length;
        return colors[index];
    }
}
