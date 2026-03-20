package com.sparkleserv.sargujapolice;

import android.app.Dialog;
import android.os.Bundle;
import android.widget.ImageButton;

import androidx.annotation.NonNull;
import androidx.fragment.app.DialogFragment;
import androidx.media3.common.MediaItem;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.PlayerView;

public class ExoPlayerDialogFragment extends DialogFragment {
    private ExoPlayer exoPlayer;
    private PlayerView playerView;

    public static ExoPlayerDialogFragment newInstance(String videoUrl) {
        ExoPlayerDialogFragment fragment = new ExoPlayerDialogFragment();
        Bundle args = new Bundle();
        args.putString("video_url", videoUrl);
        fragment.setArguments(args);
        return fragment;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        Dialog dialog = new Dialog(requireContext());
        dialog.setContentView(R.layout.dialog_exo_player);
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

        playerView = dialog.findViewById(R.id.player_view);
        ImageButton btnClose = dialog.findViewById(R.id.btn_close);

        String videoUrl = getArguments() != null ? getArguments().getString("video_url") : "";

        exoPlayer = new ExoPlayer.Builder(requireContext()).build();
        playerView.setPlayer(exoPlayer);
        MediaItem mediaItem = MediaItem.fromUri(videoUrl);
        exoPlayer.setMediaItem(mediaItem);
        exoPlayer.prepare();
        exoPlayer.play();

        btnClose.setOnClickListener(v -> dismiss());

        return dialog;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (exoPlayer != null) {
            exoPlayer.release();
            exoPlayer = null;
        }
    }
}
