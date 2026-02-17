package com.example.chatabroad;

import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.StrictMode;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.translate.Translate;
import com.google.cloud.translate.TranslateOptions;
import com.google.cloud.translate.Translation;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Locale;

class LanguageAssign {

    private String language, locale;
    private Translate translate;
    private InputStream myInputStream;
    private ConnectivityManager myConnectivityManager;
    private HashMap<String, String> localeFromCountry = new HashMap<>();


    LanguageAssign(InputStream inputStream, ConnectivityManager connectivityManager) {
        myInputStream = inputStream;
        myConnectivityManager = connectivityManager;
    }

    LanguageAssign(String country) {
        retrieveLocaleFromCountry(country);
    }

    private void retrieveLocaleFromCountry(String country) {
        switch (country.charAt(0)) {
            case 'A':
                localeFromCountry.put("Australia", "en_AU");localeFromCountry.put("Argentina", "es_AR");localeFromCountry.put("Algeria", "ar_DZ"); break;
            case 'B':
                localeFromCountry.put("Bolivia", "es_BO");localeFromCountry.put("Bahrain", "ar_BH");localeFromCountry.put("Brazil", "pt_BR");
                localeFromCountry.put("Bulgaria", "bg_BG");localeFromCountry.put("Bangladesh", "bn_BD");localeFromCountry.put("Belgium", "fr_FR"); break;
            case 'C':
                localeFromCountry.put("Chile", "es_CL");localeFromCountry.put("Canada", "en_CA");localeFromCountry.put("Czech Republic", "cs_CZ");
                localeFromCountry.put("Colombia", "es_CO");localeFromCountry.put("Costa Rica", "es_CR");localeFromCountry.put("China", "zh");
                localeFromCountry.put("Cambodia", "km_KH");localeFromCountry.put("Croatia", "hr_HR"); break;
            case 'D':
                localeFromCountry.put("Denmark", "da_DK");localeFromCountry.put("Dominican Republic", "en_DO"); break;
            case 'E':
                localeFromCountry.put("Ecuador", "es_EC");localeFromCountry.put("El Salvador", "es_SV");localeFromCountry.put("Egypt", "ar_EG");break;
            case 'F':
                localeFromCountry.put("France", "fr_FR");localeFromCountry.put("Finland", "fi_FI"); break;
            case 'G':
                localeFromCountry.put("Ghana", "en_GH");localeFromCountry.put("Germany", "de_DE");localeFromCountry.put("Greece", "el_GR"); break;
            case 'H':
                localeFromCountry.put("Hungary", "hu_HU"); break;
            case 'I':
                localeFromCountry.put("Ireland", "en_IE");localeFromCountry.put("Iraq", "ar_IQ");localeFromCountry.put("Indonesia", "zindo");
                localeFromCountry.put("Israel", "he_IL");localeFromCountry.put("Iceland", "is_IS");localeFromCountry.put("Italy", "it_IT");
                localeFromCountry.put("India", "zindi"); break;
            case 'J':
                localeFromCountry.put("Jordan", "en_JO");localeFromCountry.put("Japan", "ja_JP"); break;
            case 'K':
                localeFromCountry.put("Kuwait", "ar_KW");localeFromCountry.put("Kenya", "sw_KE"); break;
            case 'L':
                localeFromCountry.put("Laos", "lo_LA");localeFromCountry.put("Lithuania", "lt_LT");localeFromCountry.put("Lebanon", "ar_LB");
                localeFromCountry.put("Latvia", "lv_LV"); break;
            case 'M':
                localeFromCountry.put("Morocco", "ar_MA");localeFromCountry.put("Mexico", "es_MX");localeFromCountry.put("Malaysia", "ms_MY"); break;
            case 'N':
                localeFromCountry.put("Norway", "nb_NO");localeFromCountry.put("Netherlands", "nl_NL");localeFromCountry.put("Nicaragua", "es_NI");
                localeFromCountry.put("New Zealand", "en_NZ"); break;
            case 'O':
                localeFromCountry.put("Oman", "ar_OM"); break;
            case 'P':
                localeFromCountry.put("Puerto Rico", "es_PR");localeFromCountry.put("Peru", "es_PE");localeFromCountry.put("Pakistan", "ur_PK");
                localeFromCountry.put("Poland", "pl_PL");localeFromCountry.put("Portugal", "pt_PT");localeFromCountry.put("Panama", "es_PA");
                localeFromCountry.put("Paraguay", "es_PY");localeFromCountry.put("Philippines", "fil_PH"); break;
            case 'Q':
                localeFromCountry.put("Qatar", "ar_QA"); break;
            case 'R':
                localeFromCountry.put("Romania", "ro_RO");localeFromCountry.put("Russia", "ru_RU"); break;
            case 'S':
                localeFromCountry.put("South Africa", "zso");localeFromCountry.put("Spain", "es_ES");localeFromCountry.put("Saudi Arabia", "ar_SA");
                localeFromCountry.put("State of Palestine", "ar_PS");localeFromCountry.put("Sri Lanka", "zsr");localeFromCountry.put("Slovenia", "sl_SI");
                localeFromCountry.put("Sweden", "sv_SE");localeFromCountry.put("South Korea", "ko_KR");localeFromCountry.put("Slovakia", "sk_SK"); break;
            case 'T':
                localeFromCountry.put("Tunisia", "ar_TN");localeFromCountry.put("Turkey", "tr_TR");localeFromCountry.put("Thailand", "th_TH"); break;
            case 'U':
                localeFromCountry.put("United Kingdom", "en_GB");localeFromCountry.put("United States", "en_US");localeFromCountry.put("Uruguay", "es_UY");
                localeFromCountry.put("United Arab Emirates", "ar_AE");localeFromCountry.put("Ukraine", "uk_UA"); break;
            case 'V':
                localeFromCountry.put("Vietnam", "vi_VN"); break;
        }

        if (localeFromCountry.containsKey(country)) {

            locale = localeFromCountry.get(country);

            if (locale.charAt(0) == 'z') {

                if ("zindi".equals(locale)) {
                    switch (Locale.getDefault().toString()) {
                        case "hi_IN": locale = "hi_IN"; break;
                        case "bn_IN": locale = "bn_IN"; break;
                        case "en_IN": locale = "en_IN"; break;
                        case "gu_IN": locale = "gu_IN"; break;
                        case "kn_IN": locale = "kn_IN"; break;
                        case "ml_IN": locale = "ml_IN"; break;
                        case "mr_IN": locale = "mr_IN"; break;
                        case "ta_IN": locale = "ta_IN"; break;
                        case "te_IN": locale = "te_IN"; break;
                        case "ur_IN": locale = "ur_IN"; break;
                        default: locale = "hi_IN";
                    }
                } else if ("zindo".equals(locale)) {
                    switch (Locale.getDefault().toString()) {
                        case "jv_ID": locale = "jv_ID"; break;
                        case "su_ID": locale = "su_ID"; break;
                        default: locale = "id_ID";
                    }
                } else if ("zso".equals(locale)) {
                    switch (Locale.getDefault().toString()) {
                        case "af_ZA": locale = "af_ZA"; break;
                        case "zu_ZA": locale = "zu_ZA"; break;
                        default: locale = "en_ZA";
                    }
                } else if ("zsr".equals(locale)) {
                    if (Locale.getDefault().toString().equals("si_LK")) {
                        locale = "si_LK";
                    } else {
                        locale = "ta_LK";
                    }
                }
            }
            language = localeFromCountry.get(country).substring(0,2);
        } else {
            retrieveLanguageFromCountry(country);
        }
    }

    private void retrieveLanguageFromCountry(String country) {
        String[] spanish = {"Cuba","El Salvador", "Equatorial Guinea","Guatemala", "Honduras","Venezuela"};
        String[] arabic = {"Libya", "Mauritania", "Sudan", "Syria","Yemen"};
        String[] france = {"Madagascar", "Cameroon", "Ivory Coast", "Niger", "Burkina Faso","Monaco", "Chad", "Senegal", "Rwanda", " Burundi", "Benin"};

        HashMap<String, String> languageFromCountry = new HashMap<>();
        for (String s : spanish) languageFromCountry.put(s, "es");
        for (String a : arabic) languageFromCountry.put(a, "ar");
        for (String f : france) languageFromCountry.put(f, "fr");

        if (languageFromCountry.containsKey(country)) {
            language = languageFromCountry.get(country);

            if ("es".equals(language)) {
                locale = "es_ES";
            } else if ("ar".equals(language)) {
                locale = "ar_SA";
            } else if ("fr".equals(language)) {
                locale = "fr_FR";
            }
        } else {
            language = "en";
            locale = "en_GB";
        }
    }

    void getTranslateService() {
        StrictMode.ThreadPolicy policy = new StrictMode.ThreadPolicy.Builder().permitAll().build();
        StrictMode.setThreadPolicy(policy);
        try (InputStream is = myInputStream) {
            final GoogleCredentials myCredentials = GoogleCredentials.fromStream(is);
            TranslateOptions translateOptions = TranslateOptions.newBuilder().setCredentials(myCredentials).build();
            translate = translateOptions.getService();
        } catch (Exception ioe) {
            ioe.printStackTrace();
        }
    }

    String translate(String originalLanguage, String languageInput) {
        Translation translation = translate.translate(originalLanguage, Translate.TranslateOption.targetLanguage(languageInput), Translate.TranslateOption.model("base"));
        String translatedText = translation.getTranslatedText();
        return translatedText.replace("&#39;", "'");
    }

    boolean checkInternetConnection() {
        ConnectivityManager connectivityManager = myConnectivityManager;
        return connectivityManager.getNetworkInfo(ConnectivityManager.TYPE_MOBILE).getState() == NetworkInfo.State.CONNECTED ||
                connectivityManager.getNetworkInfo(ConnectivityManager.TYPE_WIFI).getState() == NetworkInfo.State.CONNECTED;
    }

    public boolean isConnected() {
        final String command = "ping -c 1 google.com";
        try {
            return Runtime.getRuntime().exec(command).waitFor() == 0;
        } catch (Exception e)  {
            e.printStackTrace();
            return false;
        }
    }

    String getLanguage() {
        return language;
    }

    public String getLocale() {
        return locale;
    }
}
