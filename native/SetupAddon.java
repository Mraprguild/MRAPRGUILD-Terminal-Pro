package com.termux.app;

import android.app.AlertDialog;
import android.content.res.AssetManager;
import android.widget.Toast;
import com.termux.terminal.TerminalSession;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Explicitly opt-in installation of the bundled, MIT-licensed shell setup.
 * Nothing is downloaded or executed until the user chooses Install.
 */
final class SetupAddon {
    private static final String ASSET_ROOT = "mraprguild-setup";
    private static final String HOME_FOLDER = "mraprguild-full-setup";

    static void show(TermuxActivity activity) {
        File bash = new File(activity.getFilesDir(), "usr/bin/bash");
        if (!bash.isFile()) {
            Toast.makeText(activity, "Termux bootstrap is not ready yet.", Toast.LENGTH_LONG).show();
            return;
        }
        new AlertDialog.Builder(activity)
            .setTitle("MRAPRGUILD Full Setup")
            .setMessage("Install the bundled welcome dashboard, 7 shell themes, setup manager and extra keys? " +
                "The installer updates Termux packages and changes your Bash startup configuration. " +
                "Existing terminal colors and settings are preserved, with backups made.")
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Install", (dialog, which) -> install(activity))
            .show();
    }

    private static void install(TermuxActivity activity) {
        try {
            File dest = new File(new File(activity.getFilesDir(), "home"), HOME_FOLDER);
            copyAssetTree(activity.getAssets(), ASSET_ROOT, dest);
            if (!new File(dest, "setup.sh").isFile()) throw new IOException("Setup script is missing");

            TerminalSession previous = activity.getCurrentSession();
            activity.mTermuxTerminalSessionClient.addNewSession(false, "MRAPRGUILD Setup");
            TerminalSession session = activity.getCurrentSession();
            if (session == null || session == previous) {
                throw new IOException("Could not create a setup terminal session");
            }
            final byte[] command = "bash \"$HOME/mraprguild-full-setup/setup.sh\"\n".getBytes(StandardCharsets.UTF_8);
            sendWhenRunning(activity, session, command, 0);
        } catch (Exception e) {
            Toast.makeText(activity, "Setup was not started: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private static void sendWhenRunning(TermuxActivity activity, TerminalSession session, byte[] command, int attempt) {
        if (session.isRunning()) {
            session.write(command, 0, command.length);
        } else if (attempt < 10) {
            activity.getWindow().getDecorView().postDelayed(
                () -> sendWhenRunning(activity, session, command, attempt + 1), 400);
        } else {
            Toast.makeText(activity, "Open the setup session and run: bash ~/mraprguild-full-setup/setup.sh",
                Toast.LENGTH_LONG).show();
        }
    }

    private static void copyAssetTree(AssetManager assets, String assetPath, File destination) throws IOException {
        String[] children = assets.list(assetPath);
        if (children == null || children.length == 0) {
            File parent = destination.getParentFile();
            if (!parent.isDirectory() && !parent.mkdirs()) throw new IOException("Could not create folder");
            try (InputStream in = assets.open(assetPath); FileOutputStream out = new FileOutputStream(destination)) {
                byte[] buffer = new byte[8192]; int n;
                while ((n = in.read(buffer)) != -1) out.write(buffer, 0, n);
            }
            return;
        }
        if (!destination.isDirectory() && !destination.mkdirs()) throw new IOException("Could not create directory");
        for (String name : children) {
            if (name.equals(".") || name.equals("..") || name.contains("/") || name.contains("\\"))
                throw new IOException("Unsafe asset filename");
            copyAssetTree(assets, assetPath + "/" + name, new File(destination, name));
        }
    }
}
