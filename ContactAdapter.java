package com.example.contactlistapp;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class ContactAdapter extends RecyclerView.Adapter<ContactAdapter.ContactViewHolder> {
    public interface OnContactClickListener {
        void onContactClick(Contact contact);
    }

    private final Context context;
    private final OnContactClickListener listener;
    private final Runnable onDataChanged;
    private final List<Contact> allContacts = new ArrayList<>();
    private final List<Contact> visibleContacts = new ArrayList<>();
    private String currentQuery = "";

    public ContactAdapter(Context context, OnContactClickListener listener, Runnable onDataChanged) {
        this.context = context;
        this.listener = listener;
        this.onDataChanged = onDataChanged;
    }

    public void submitContacts(List<Contact> contacts) {
        allContacts.clear();
        allContacts.addAll(contacts);
        Collections.sort(allContacts, new Comparator<Contact>() {
            @Override
            public int compare(Contact first, Contact second) {
                return first.getName().compareToIgnoreCase(second.getName());
            }
        });
        filterByName(currentQuery);
    }

    public void filterByName(String query) {
        currentQuery = query == null ? "" : query.trim();
        String normalizedQuery = currentQuery.toLowerCase(Locale.US);

        visibleContacts.clear();
        if (normalizedQuery.isEmpty()) {
            visibleContacts.addAll(allContacts);
        } else {
            for (Contact contact : allContacts) {
                if (contact.getName().toLowerCase(Locale.US).contains(normalizedQuery)) {
                    visibleContacts.add(contact);
                }
            }
        }

        notifyDataSetChanged();
        if (onDataChanged != null) {
            onDataChanged.run();
        }
    }

    @NonNull
    @Override
    public ContactViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_contact, parent, false);
        return new ContactViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ContactViewHolder holder, int position) {
        final Contact contact = visibleContacts.get(position);
        holder.nameText.setText(contact.getName());
        holder.phoneText.setText(contact.getPhone());
        bindAvatar(holder.avatarImage, contact);
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                listener.onContactClick(contact);
            }
        });
    }

    @Override
    public int getItemCount() {
        return visibleContacts.size();
    }

    private void bindAvatar(ImageView imageView, Contact contact) {
        GradientDrawable background = new GradientDrawable();
        background.setShape(GradientDrawable.OVAL);
        background.setColor(contact.getAvatarColor());
        imageView.setBackground(background);
        imageView.setClipToOutline(true);

        if (!TextUtils.isEmpty(contact.getPhotoUri())) {
            imageView.setPadding(0, 0, 0, 0);
            imageView.setImageURI(Uri.parse(contact.getPhotoUri()));
        } else {
            int padding = imageView.getResources().getDimensionPixelSize(R.dimen.avatar_icon_padding);
            imageView.setPadding(padding, padding, padding, padding);
            imageView.setImageResource(contact.getAvatarResId());
        }
    }

    static class ContactViewHolder extends RecyclerView.ViewHolder {
        private final ImageView avatarImage;
        private final TextView nameText;
        private final TextView phoneText;

        ContactViewHolder(@NonNull View itemView) {
            super(itemView);
            avatarImage = itemView.findViewById(R.id.avatarImage);
            nameText = itemView.findViewById(R.id.nameText);
            phoneText = itemView.findViewById(R.id.phoneText);
        }
    }
}
