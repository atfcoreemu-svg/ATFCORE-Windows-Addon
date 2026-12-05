package com.winlator.core;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.LocaleList;

import androidx.preference.PreferenceManager;

import java.util.Locale;

public class LocaleHelper {
    // Order matches @array/language_entries.
    private static final String[] supportedLocales = {"en_US", "pt_BR", "ru_RU", "es_ES", "ja_JP", "zh_CN"};
    // glibc locales present in the rootfs, for Wine's LC_ALL (Spanish has none: English).
    private static final String[] wineLocales = {"en_US", "pt_BR", "ru_RU", "ja_JP", "zh_CN"};

    /**
     * ATFCORE passes its language (a BCP 47 tag such as "pt-BR") when it opens a game: the add-on
     * then uses it too, and keeps it for when it is opened on its own. Unsupported languages keep
     * the current choice. Returns true when the language changed.
     */
    public static boolean setFromATFCORE(Context context, String languageTag) {
        if (languageTag == null || languageTag.isEmpty()) return false;
        String language = Locale.forLanguageTag(languageTag).getLanguage();
        for (int i = 0; i < supportedLocales.length; i++) {
            if (!supportedLocales[i].startsWith(language + "_")) continue;
            SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(context);
            if (preferences.getInt("lc_index", -1) == i) return false;
            preferences.edit().putInt("lc_index", i).commit();
            return true;
        }
        return false;
    }

    public static int getLocaleIndex(Context context) {
        Configuration configuration = context.getResources().getConfiguration();
        LocaleList localeList = configuration.getLocales();
        String locale = !localeList.isEmpty() ? localeList.get(0).toString() : "";

        for (int i = 0; i < supportedLocales.length; i++) {
            if (locale.startsWith(supportedLocales[i].substring(0, 2))) return i;
        }
        return 0;
    }

    public static Context setSystemLocale(Context context) {
        SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(context);
        int index = preferences.getInt("lc_index", -1);

        if (index < 0 || index >= supportedLocales.length) return context;
        Locale locale = new Locale(supportedLocales[index].substring(0, 2));
        Locale.setDefault(locale);

        Configuration configuration = context.getResources().getConfiguration();
        configuration.setLocale(locale);
        configuration.setLayoutDirection(locale);
        return context.createConfigurationContext(configuration);
    }

    public static void setEnvVars(EnvVars envVars) {
        Locale locale = Locale.getDefault();
        for (String name : wineLocales) {
            if (locale.toString().startsWith(name.substring(0, 2))) {
                envVars.put("LC_ALL", name+".UTF-8");
                return;
            }
        }

        envVars.put("LC_ALL", "en_US.UTF-8");
    }
}
