package com.example.dealfinder.ui.freegame;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.core.content.ContextCompat;
import androidx.core.text.HtmlCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.example.dealfinder.R;
import com.example.dealfinder.data.model.FreeGame;
import com.example.dealfinder.data.repository.Resource;
import com.example.dealfinder.databinding.FragmentFreeGameDetailBinding;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Sürekli ücretsiz (free-to-play) oyunun uygulama içi detay ekranı.
 * Fiyat ve takip listesi yoktur (oyun zaten ücretsiz); tarayıcı yalnızca
 * "Ücretsiz oyna" butonuyla, kullanıcı isterse açılır.
 */
public class FreeGameDetailFragment extends Fragment {

    private static final String ARG_ID = "free_game_id";
    private static final String ARG_TITLE = "free_game_title";
    private static final String ARG_THUMB = "free_game_thumb";
    private static final String ARG_SHORT_DESC = "free_game_short_desc";
    private static final String ARG_URL = "free_game_url";
    private static final String ARG_GENRE = "free_game_genre";
    private static final String ARG_PUBLISHER = "free_game_publisher";
    private static final String ARG_DEVELOPER = "free_game_developer";
    private static final String ARG_RELEASE = "free_game_release";

    private FragmentFreeGameDetailBinding binding;
    private FreeGameDetailViewModel viewModel;
    private FreeGame game;

    /**
     * Listedeki/aramadaki ücretsiz oyundan bu ekranın argümanlarını üretir.
     */
    @NonNull
    public static Bundle argsFor(@NonNull FreeGame game) {
        Bundle args = new Bundle();
        args.putInt(ARG_ID, game.getId());
        args.putString(ARG_TITLE, game.getTitle());
        args.putString(ARG_THUMB, game.getThumbnail());
        args.putString(ARG_SHORT_DESC, game.getShortDescription());
        args.putString(ARG_URL, game.getGameUrl());
        args.putString(ARG_GENRE, game.getGenre());
        args.putString(ARG_PUBLISHER, game.getPublisher());
        args.putString(ARG_DEVELOPER, game.getDeveloper());
        args.putString(ARG_RELEASE, game.getReleaseDate());
        return args;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentFreeGameDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Bundle args = requireArguments();
        game = FreeGame.copyOf(
                args.getInt(ARG_ID),
                args.getString(ARG_TITLE),
                args.getString(ARG_THUMB),
                args.getString(ARG_SHORT_DESC),
                args.getString(ARG_URL),
                args.getString(ARG_GENRE),
                args.getString(ARG_PUBLISHER),
                args.getString(ARG_DEVELOPER),
                args.getString(ARG_RELEASE));

        bindBasics(game);
        binding.btnPlay.setOnClickListener(v -> openGamePage());

        viewModel = new ViewModelProvider(this).get(FreeGameDetailViewModel.class);
        viewModel.getDetail().observe(getViewLifecycleOwner(), this::renderDetail);
        viewModel.load(game.getId());
    }

    private void bindBasics(FreeGame g) {
        Context context = requireContext();
        Glide.with(binding.ivBanner)
                .load(g.getThumbnail())
                .placeholder(R.drawable.ic_placeholder_game)
                .error(R.drawable.ic_placeholder_game)
                .centerCrop()
                .into(binding.ivBanner);

        binding.tvTitle.setText(g.getTitle());
        setTextOrGone(binding.tvShortDescription, g.getShortDescription());

        setBadgeColor(binding.tvFreeBadge, ContextCompat.getColor(context, R.color.free_badge_bg));
        if (!TextUtils.isEmpty(g.getGenre())) {
            binding.tvGenreBadge.setText(g.getGenre().trim());
            binding.tvGenreBadge.setVisibility(View.VISIBLE);
            setBadgeColor(binding.tvGenreBadge, ContextCompat.getColor(context, R.color.neon_purple));
        }

        setLabeled(binding.tvPublisher, R.string.free_detail_publisher, g.getPublisher());
        setLabeled(binding.tvDeveloper, R.string.free_detail_developer, g.getDeveloper());
        setLabeled(binding.tvReleaseDate, R.string.free_detail_release, formatReleaseDate(g.getReleaseDate()));
        binding.btnPlay.setEnabled(!TextUtils.isEmpty(g.getGameUrl()));
    }

    private void renderDetail(@Nullable Resource<FreeGame> resource) {
        if (resource == null) {
            return;
        }
        switch (resource.getStatus()) {
            case LOADING:
                binding.progressDescription.setVisibility(View.VISIBLE);
                break;
            case SUCCESS:
                binding.progressDescription.setVisibility(View.GONE);
                FreeGame full = resource.getData();
                if (full == null) {
                    break;
                }
                String description = full.getDescription();
                if (!TextUtils.isEmpty(description)) {
                    binding.tvDescription.setText(toDisplayText(description));
                    binding.tvDescription.setVisibility(View.VISIBLE);
                }
                bindRequirements(full.getMinimumSystemRequirements());
                break;
            case ERROR:
                // Uzun açıklama gelmese de kısa açıklama ve bilgiler ekranda kalır
                binding.progressDescription.setVisibility(View.GONE);
                binding.tvDescription.setText(R.string.free_detail_desc_error);
                binding.tvDescription.setVisibility(View.VISIBLE);
                break;
        }
    }

    private void bindRequirements(@Nullable FreeGame.SystemRequirements req) {
        if (req == null) {
            return;
        }
        StringBuilder sb = new StringBuilder();
        appendRequirement(sb, R.string.req_os, req.getOs());
        appendRequirement(sb, R.string.req_cpu, req.getProcessor());
        appendRequirement(sb, R.string.req_memory, req.getMemory());
        appendRequirement(sb, R.string.req_graphics, req.getGraphics());
        appendRequirement(sb, R.string.req_storage, req.getStorage());
        if (sb.length() > 0) {
            binding.tvRequirements.setText(sb.toString());
            binding.layoutRequirements.setVisibility(View.VISIBLE);
        }
    }

    private void appendRequirement(StringBuilder sb, @StringRes int label, @Nullable String value) {
        if (TextUtils.isEmpty(value) || "?".equals(value.trim())) {
            return;
        }
        if (sb.length() > 0) {
            sb.append('\n');
        }
        sb.append(getString(label)).append(": ").append(value.trim());
    }

    /** Oyunun resmi sayfası (FreeToGame yönlendirmesi) yalnızca butona basılınca açılır. */
    private void openGamePage() {
        if (TextUtils.isEmpty(game.getGameUrl())) {
            return;
        }
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(game.getGameUrl())));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(requireContext(), R.string.error_no_browser, Toast.LENGTH_SHORT).show();
        }
    }

    /** FreeToGame açıklamaları satır sonları ve HTML karakter kodları (&#039;) içerir. */
    private static CharSequence toDisplayText(String raw) {
        String html = TextUtils.htmlEncode(raw.trim())
                .replace("&amp;#", "&#")
                .replace("&amp;quot;", "&quot;")
                .replace("\r\n", "\n")
                .replace("\n", "<br>");
        return HtmlCompat.fromHtml(html, HtmlCompat.FROM_HTML_MODE_LEGACY);
    }

    /** "2020-06-02" → cihaz diline göre "2 Haz 2020"; çözülemezse olduğu gibi. */
    @Nullable
    static String formatReleaseDate(@Nullable String isoDate) {
        if (TextUtils.isEmpty(isoDate)) {
            return null;
        }
        try {
            Date date = new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).parse(isoDate);
            return date == null ? isoDate : DateFormat.getDateInstance(DateFormat.MEDIUM).format(date);
        } catch (ParseException e) {
            return isoDate;
        }
    }

    private void setLabeled(android.widget.TextView view, @StringRes int format, @Nullable String value) {
        if (TextUtils.isEmpty(value)) {
            view.setVisibility(View.GONE);
        } else {
            view.setText(getString(format, value.trim()));
            view.setVisibility(View.VISIBLE);
        }
    }

    private static void setTextOrGone(android.widget.TextView view, @Nullable String value) {
        if (TextUtils.isEmpty(value)) {
            view.setVisibility(View.GONE);
        } else {
            view.setText(value.trim());
            view.setVisibility(View.VISIBLE);
        }
    }

    private static void setBadgeColor(View view, int color) {
        Drawable background = view.getBackground();
        if (background != null) {
            Drawable mutated = background.mutate();
            if (mutated instanceof GradientDrawable) {
                ((GradientDrawable) mutated).setColor(color);
            }
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
