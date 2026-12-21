package com.example.dealfinder.ui.assistant;

import android.graphics.Typeface;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;

import androidx.annotation.ColorInt;
import androidx.annotation.NonNull;

/**
 * Dil modelinin döndürdüğü basit Markdown'ı (kalın yazı, başlık, madde işareti)
 * TextView'da gösterilecek biçimli metne çevirir. Tam bir Markdown motoru değildir;
 * sohbet balonlarında en sık görülen işaretleri kapsar.
 */
final class ChatMarkdown {

    private ChatMarkdown() {
    }

    @NonNull
    static CharSequence render(@NonNull String markdown, @ColorInt int accentColor) {
        SpannableStringBuilder out = new SpannableStringBuilder();
        String[] lines = markdown.replace("\r", "").split("\n", -1);
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            String trimmed = line.trim();
            boolean heading = false;

            if (trimmed.startsWith("#")) {
                // "### Başlık" -> kalın başlık
                trimmed = trimmed.replaceFirst("^#+\\s*", "");
                heading = true;
                line = trimmed;
            } else if (trimmed.startsWith("* ") || trimmed.startsWith("- ")) {
                // Madde işareti; girintiyi koru
                int indent = line.indexOf(trimmed.charAt(0));
                line = line.substring(0, indent) + "• " + trimmed.substring(2).trim();
            }

            int lineStart = out.length();
            appendWithBold(out, line, accentColor);
            if (heading) {
                out.setSpan(new StyleSpan(Typeface.BOLD), lineStart, out.length(),
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                out.setSpan(new ForegroundColorSpan(accentColor), lineStart, out.length(),
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
            if (i < lines.length - 1) {
                out.append('\n');
            }
        }
        return out;
    }

    /** "**metin**" parçalarını kalın ve vurgu renginde ekler. */
    private static void appendWithBold(SpannableStringBuilder out, String line, @ColorInt int accentColor) {
        int pos = 0;
        while (pos < line.length()) {
            int open = line.indexOf("**", pos);
            int close = open < 0 ? -1 : line.indexOf("**", open + 2);
            if (open < 0 || close < 0) {
                out.append(line.substring(pos));
                return;
            }
            out.append(line, pos, open);
            int start = out.length();
            out.append(line, open + 2, close);
            out.setSpan(new StyleSpan(Typeface.BOLD), start, out.length(),
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            out.setSpan(new ForegroundColorSpan(accentColor), start, out.length(),
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            pos = close + 2;
        }
    }
}
