package com.example.dealfinder.ui.detail;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bumptech.glide.Glide;
import com.example.dealfinder.R;
import com.example.dealfinder.data.model.DealLookup;
import com.example.dealfinder.data.model.GameInfo;
import com.example.dealfinder.databinding.FragmentDetailBinding;
import com.example.dealfinder.util.Constants;
import com.example.dealfinder.util.ImageUrls;
import com.example.dealfinder.util.PriceFormatter;

import java.util.List;

/**
 * Oyunun büyük kapak görselini, Metacritic/Steam puanlarını, tüm mağazalardaki
 * güncel fiyatlarını, takip listesi ekleme/çıkarma ve satın alma aksiyonlarını gösteren ekran.
 */
public class DetailFragment extends Fragment {

    private FragmentDetailBinding binding;
    private DetailViewModel viewModel;
    private StorePriceAdapter storePriceAdapter;

    private String gameId = "";
    private String gameTitle = "";
    private String gameThumb = "";
    private String bestDealId = "";
    private String bestStoreId = "";
    private double bestCurrentPrice = 0.0;
    /** Mağaza fiyatları yüklenene kadar false; fiyatı bilinmeyen oyun takibe eklenmez. */
    private boolean priceKnown = false;

    private String metacriticScore = "";
    private String steamRatingText = "";
    private String steamRatingPercent = "";
    private boolean isInWatchlist = false;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(DetailViewModel.class);
        readArguments();
        setupUi();
        observeViewModel();

        // Puan bilgisi argümanlarla gelmediyse /deals?id= üzerinden tamamla
        boolean missingRatings = (metacriticScore == null || metacriticScore.isEmpty())
                && (steamRatingPercent == null || steamRatingPercent.isEmpty());
        viewModel.loadGameDetail(gameId, bestDealId, missingRatings);
    }

    private void readArguments() {
        Bundle args = getArguments();
        if (args == null) {
            return;
        }
        gameId = args.getString(Constants.ARG_GAME_ID, "");
        gameTitle = args.getString(Constants.ARG_GAME_TITLE, "");
        gameThumb = args.getString(Constants.ARG_GAME_THUMB, "");
        bestDealId = args.getString(Constants.ARG_DEAL_ID, "");
        metacriticScore = args.getString(Constants.ARG_METACRITIC_SCORE, "");
        steamRatingText = args.getString(Constants.ARG_STEAM_RATING_TEXT, "");
        steamRatingPercent = args.getString(Constants.ARG_STEAM_RATING_PERCENT, "");
    }

    private void setupUi() {
        binding.tvGameTitle.setText(gameTitle);
        loadBannerImage(gameThumb);
        renderRatings();

        storePriceAdapter = new StorePriceAdapter(deal -> openDealInBrowser(deal.getDealID()));
        binding.rvStorePrices.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvStorePrices.setAdapter(storePriceAdapter);

        binding.btnRetry.setOnClickListener(v -> viewModel.retry());

        // En ucuz fırsat bağlantısını tarayıcıda aç
        binding.btnBuyBest.setOnClickListener(v -> openDealInBrowser(bestDealId));
        binding.btnBuyBest.setEnabled(bestDealId != null && !bestDealId.isEmpty());

        // Takip listesine ekle / takipten çıkar
        binding.btnWatchlistToggle.setOnClickListener(v -> {
            if (gameId.isEmpty()) {
                return;
            }
            if (isInWatchlist) {
                viewModel.removeFromWatchlist(gameId);
                Toast.makeText(requireContext(), R.string.detail_removed_toast, Toast.LENGTH_SHORT).show();
            } else if (DetailViewModel.canTrackPrice(priceKnown, bestCurrentPrice)) {
                viewModel.addToWatchlist(
                        gameId,
                        gameTitle,
                        gameThumb,
                        bestCurrentPrice,
                        bestDealId,
                        bestStoreId
                );
                Toast.makeText(requireContext(), R.string.detail_added_toast, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void observeViewModel() {
        viewModel.getStoresMap().observe(getViewLifecycleOwner(), storesMap ->
                storePriceAdapter.setStoreMap(storesMap)
        );

        if (!gameId.isEmpty()) {
            viewModel.isGameInWatchlist(gameId).observe(getViewLifecycleOwner(), inWatchlist -> {
                isInWatchlist = Boolean.TRUE.equals(inWatchlist);
                binding.btnWatchlistToggle.setText(
                        isInWatchlist ? R.string.detail_remove_watchlist : R.string.detail_add_watchlist
                );
                updateWatchlistButton();
            });
        }

        // /deals?id= ile tamamlanan Metacritic ve Steam puanlarını dinle
        viewModel.getDealLookup().observe(getViewLifecycleOwner(), lookup -> {
            if (lookup == null || lookup.getGameInfo() == null) {
                return;
            }
            DealLookup.DealGameInfo info = lookup.getGameInfo();
            if (info.getMetacriticScore() != null && !info.getMetacriticScore().isEmpty()) {
                metacriticScore = info.getMetacriticScore();
            }
            if (info.getSteamRatingPercent() != null && !info.getSteamRatingPercent().isEmpty()) {
                steamRatingPercent = info.getSteamRatingPercent();
            }
            if (info.getSteamRatingText() != null && !info.getSteamRatingText().isEmpty()) {
                steamRatingText = info.getSteamRatingText();
            }
            renderRatings();
        });

        // /games?id= yanıtını dinle
        viewModel.getGameInfo().observe(getViewLifecycleOwner(), resource -> {
            if (resource == null) {
                return;
            }
            switch (resource.getStatus()) {
                case LOADING:
                    binding.progressBar.setVisibility(View.VISIBLE);
                    binding.layoutError.setVisibility(View.GONE);
                    binding.tvNoDeals.setVisibility(View.GONE);
                    break;

                case SUCCESS:
                    binding.progressBar.setVisibility(View.GONE);
                    binding.layoutError.setVisibility(View.GONE);
                    bindGameInfo(resource.getData());
                    break;

                case ERROR:
                    binding.progressBar.setVisibility(View.GONE);
                    binding.tvNoDeals.setVisibility(View.GONE);
                    binding.layoutError.setVisibility(View.VISIBLE);
                    binding.tvErrorMessage.setText(resource.getErrorMessageResId());
                    break;
            }
        });
    }

    private void bindGameInfo(@Nullable GameInfo gameInfo) {
        if (gameInfo == null) {
            binding.tvNoDeals.setVisibility(View.VISIBLE);
            return;
        }

        if (gameInfo.getInfo() != null) {
            if (!gameInfo.getInfo().getTitle().isEmpty()) {
                gameTitle = gameInfo.getInfo().getTitle();
                binding.tvGameTitle.setText(gameTitle);
            }
            if (gameInfo.getInfo().getThumb() != null && !gameInfo.getInfo().getThumb().isEmpty()) {
                gameThumb = gameInfo.getInfo().getThumb();
                loadBannerImage(gameThumb);
            }
        }

        if (gameInfo.getCheapestPriceEver() != null && gameInfo.getCheapestPriceEver().getPrice() != null) {
            String cheapestEverText = PriceFormatter.formatPrice(
                    requireContext(),
                    gameInfo.getCheapestPriceEver().getPriceValue()
            );
            binding.tvCheapestEver.setText(getString(R.string.detail_cheapest_ever, cheapestEverText));
            binding.tvCheapestEver.setVisibility(View.VISIBLE);
        }

        List<GameInfo.GameDeal> deals = gameInfo.getDeals();
        if (deals.isEmpty()) {
            binding.tvNoDeals.setVisibility(View.VISIBLE);
            storePriceAdapter.submitList(null);
            return;
        }

        binding.tvNoDeals.setVisibility(View.GONE);
        storePriceAdapter.submitList(deals);

        GameInfo.GameDeal cheapest = gameInfo.getCheapestCurrentDeal();
        if (cheapest != null) {
            bestDealId = cheapest.getDealID();
            bestStoreId = cheapest.getStoreID();
            bestCurrentPrice = cheapest.getPriceValue();
            priceKnown = true;
            updateWatchlistButton();
            binding.btnBuyBest.setEnabled(!bestDealId.isEmpty());

            // Puanlar hâlâ eksikse en ucuz dealID üzerinden puanları çek
            if (PriceFormatter.parseIntSafe(metacriticScore) == 0
                    && PriceFormatter.parseIntSafe(steamRatingPercent) == 0) {
                viewModel.loadRatingsByDealId(bestDealId);
            }
        }
    }

    /**
     * Bedava oyunlar takip listesine eklenemez (fiyatı düşemez): buton gizlenir,
     * yerine bilgi yazısı çıkar. Daha önce eklenmişse çıkarabilmek için buton kalır.
     */
    private void updateWatchlistButton() {
        if (binding == null) {
            return;
        }
        boolean free = priceKnown && !DetailViewModel.canTrackPrice(true, bestCurrentPrice);
        boolean showButton = isInWatchlist || !free;
        binding.btnWatchlistToggle.setVisibility(showButton ? View.VISIBLE : View.GONE);
        binding.btnWatchlistToggle.setEnabled(isInWatchlist || priceKnown);
        binding.tvFreeNoTracking.setVisibility(showButton ? View.GONE : View.VISIBLE);
    }

    private void renderRatings() {
        int mc = PriceFormatter.parseIntSafe(metacriticScore);
        if (mc > 0) {
            binding.tvMetacriticValue.setText(mc + " / 100");
        } else {
            binding.tvMetacriticValue.setText(R.string.detail_not_available);
        }

        int steamPct = PriceFormatter.parseIntSafe(steamRatingPercent);
        if (steamPct > 0) {
            String rating = steamPct + "%";
            if (steamRatingText != null && !steamRatingText.trim().isEmpty()) {
                rating = rating + " · " + steamRatingText;
            }
            binding.tvSteamRatingValue.setText(rating);
        } else {
            binding.tvSteamRatingValue.setText(R.string.detail_not_available);
        }
    }

    private void loadBannerImage(@Nullable String url) {
        Glide.with(binding.ivGameBanner)
                .load(ImageUrls.forBanner(url))
                .placeholder(R.drawable.ic_placeholder_game)
                .error(R.drawable.ic_placeholder_game)
                .centerCrop()
                .into(binding.ivGameBanner);
    }

    /**
     * CheapShark yönlendirme bağlantısını cihazın varsayılan tarayıcısında açar.
     */
    private void openDealInBrowser(@Nullable String dealId) {
        if (dealId == null || dealId.trim().isEmpty()) {
            return;
        }
        String url = Constants.REDIRECT_URL_PREFIX + dealId;
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(requireContext(), R.string.detail_browser_error, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
