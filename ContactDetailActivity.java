package com.example.contactlistapp;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

public class ContactDetailActivity extends Activity {
    private static final String EXTRA_NAME = "extra_name";
    private static final String EXTRA_PHONE = "extra_phone";
    private static final String EXTRA_EMAIL = "extra_email";
    private static final String EXTRA_AVATAR_RES = "extra_avatar_res";
    private static final String EXTRA_AVATAR_COLOR = "extra_avatar_color";
    private static final String EXTRA_PHOTO_URI = "extra_photo_uri";

    public static void open(Context context, Contact contact) {
        Intent intent = new Intent(context, ContactDetailActivity.class);
        intent.putExtra(EXTRA_NAME, contact.getName());
        intent.putExtra(EXTRA_PHONE, contact.getPhone());
        intent.putExtra(EXTRA_EMAIL, contact.getEmail());
        intent.putExtra(EXTRA_AVATAR_RES, contact.getAvatarResId());
        intent.putExtra(EXTRA_AVATAR_COLOR, contact.getAvatarColor());
        intent.putExtra(EXTRA_PHOTO_URI, contact.getPhotoUri());
        context.startActivity(intent);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contact_detail);

        ImageButton backButton = findViewById(R.id.backButton);
        ImageView detailAvatarImage = findViewById(R.id.detailAvatarImage);
        TextView detailNameText = findViewById(R.id.detailNameText);
        TextView detailPhoneText = findViewById(R.id.detailPhoneText);
        TextView detailEmailText = findViewById(R.id.detailEmailText);
        Button callButton = findViewById(R.id.callButton);

        String name = getIntent().getStringExtra(EXTRA_NAME);
        final String phone = getIntent().getStringExtra(EXTRA_PHONE);
        String email = getIntent().getStringExtra(EXTRA_EMAIL);
        String photoUri = getIntent().getStringExtra(EXTRA_PHOTO_URI);
        int avatarResId = getIntent().getIntExtra(EXTRA_AVATAR_RES, R.drawable.ic_person);
        int avatarColor = getIntent().getIntExtra(EXTRA_AVATAR_COLOR, 0xFF3D5A80);

        detailNameText.setText(name);
        detailPhoneText.setText(phone);
        detailEmailText.setText(TextUtils.isEmpty(email) ? getString(R.string.no_email) : email);
        bindAvatar(detailAvatarImage, avatarResId, avatarColor, photoUri);

        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

        callButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(Intent.ACTION_DIAL);
                intent.setData(Uri.parse("tel:" + Uri.encode(phone)));
                startActivity(intent);
            }
        });
    }

    private void bindAvatar(ImageView imageView, int avatarResId, int avatarColor, String photoUri) {
        GradientDrawable background = new GradientDrawable();
        background.setShape(GradientDrawable.OVAL);
        background.setColor(avatarColor);
        imageView.setBackground(background);
        imageView.setClipToOutline(true);

        if (!TextUtils.isEmpty(photoUri)) {
            imageView.setPadding(0, 0, 0, 0);
            imageView.setImageURI(Uri.parse(photoUri));
        } else {
            int padding = getResources().getDimensionPixelSize(R.dimen.detail_avatar_icon_padding);
            imageView.setPadding(padding, padding, padding, padding);
            imageView.setImageResource(avatarResId);
        }
    }
}
