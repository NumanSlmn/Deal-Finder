package com.example.dealfinder.ui.assistant;

import android.os.Bundle;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.dealfinder.databinding.FragmentAssistantBinding;
import com.google.android.material.chip.Chip;

/**
 * EVREN yapay zeka asistanıyla sohbet ekranı.
 * Kullanıcı soru yazar veya hazır önerilerden birine dokunur; yanıtlar balon olarak listelenir.
 */
public class AssistantFragment extends Fragment {

    private FragmentAssistantBinding binding;
    private AssistantViewModel viewModel;
    private ChatAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAssistantBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(AssistantViewModel.class);

        binding.cardNotConfigured.setVisibility(viewModel.isConfigured() ? View.GONE : View.VISIBLE);

        adapter = new ChatAdapter();
        LinearLayoutManager layoutManager = new LinearLayoutManager(requireContext());
        layoutManager.setStackFromEnd(true);
        binding.rvChat.setLayoutManager(layoutManager);
        binding.rvChat.setAdapter(adapter);

        setupSuggestions();
        setupInput();
        observeViewModel();
    }

    private void setupSuggestions() {
        Chip[] chips = {binding.chipSuggestion1, binding.chipSuggestion2, binding.chipSuggestion3};
        for (Chip chip : chips) {
            chip.setOnClickListener(v -> viewModel.send(chip.getText().toString()));
        }
        binding.btnClearChat.setOnClickListener(v -> viewModel.clearConversation());
    }

    private void setupInput() {
        binding.btnSend.setOnClickListener(v -> sendCurrentInput());
        binding.etMessage.setOnEditorActionListener((v, actionId, event) -> {
            boolean enterPressed = event != null
                    && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                    && event.getAction() == KeyEvent.ACTION_DOWN;
            if (actionId == EditorInfo.IME_ACTION_SEND || enterPressed) {
                sendCurrentInput();
                return true;
            }
            return false;
        });
    }

    private void sendCurrentInput() {
        CharSequence text = binding.etMessage.getText();
        if (text == null || text.toString().trim().isEmpty()) {
            return;
        }
        viewModel.send(text.toString());
        binding.etMessage.setText("");
    }

    private void observeViewModel() {
        viewModel.getItems().observe(getViewLifecycleOwner(), items -> {
            adapter.submitList(items, () -> {
                if (binding != null && adapter.getItemCount() > 0) {
                    binding.rvChat.scrollToPosition(adapter.getItemCount() - 1);
                }
            });
            boolean started = viewModel.hasUserMessages();
            binding.suggestionScroll.setVisibility(started ? View.GONE : View.VISIBLE);
            binding.btnClearChat.setVisibility(started ? View.VISIBLE : View.GONE);
        });

        viewModel.isLoading().observe(getViewLifecycleOwner(), loading -> {
            boolean isLoading = Boolean.TRUE.equals(loading);
            binding.layoutTyping.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            binding.btnSend.setEnabled(!isLoading);
            binding.chipSuggestion1.setEnabled(!isLoading);
            binding.chipSuggestion2.setEnabled(!isLoading);
            binding.chipSuggestion3.setEnabled(!isLoading);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
