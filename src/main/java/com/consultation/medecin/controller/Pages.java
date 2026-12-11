package com.consultation.medecin.controller;

import framework.util.ModAndView;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

final class Pages {
    private Pages() {
    }

    static ModAndView redirect(String path) {
        return new ModAndView("redirect:" + path);
    }

    static ModAndView redirectWithError(String path, String message) {
        String separator = path.contains("?") ? "&" : "?";
        return redirect(path + separator + "erreur=" + URLEncoder.encode(message, StandardCharsets.UTF_8));
    }

    static ModAndView view(String name, Object... keyValues) {
        ModAndView mav = new ModAndView(name);
        for (int i = 0; i + 1 < keyValues.length; i += 2) {
            if (keyValues[i + 1] != null) {
                mav.addValue((String) keyValues[i], keyValues[i + 1]);
            }
        }
        return mav;
    }
}
