/*
 * Copyright (c) 2021-2026 Arman Jussupgaliyev
 */


import java.util.Enumeration;

import cc.nnproject.json.JSONObject;

public class TranslateThread extends Thread {
	
	protected ITranslateUI ui;
	protected boolean r;
	private boolean b;
	private int i;
	protected boolean d;

	public TranslateThread(ITranslateUI ui) {
		super("Translate Thread");
		this.ui = ui;
	}

	public final void run() {
		try {
			while (ui.running()) {
				if (b) {
					if (i > 0) i--;
					else {
						action();
						b = false;
					}
				}
				Thread.sleep(500L);
				Thread.yield();
			}
		} catch (InterruptedException e) {
		}
	}

	/** Поставить таймер на 2.5 секунд */
	public final void schedule() {
		schedule(5);
	}
	
	public final void scheduleRetext() {
		schedule(1);
		r = true;
	}
	
	public final void setDownload() {
		d = true;
	}

	/** Поставить таймер на 0 секунд <br>
	 * перевод осуществится при следующем шаге */
	public final void now() {
		schedule(0);
	}

	/** Выполнить перевод через i*0.5 секунд */
	public final void schedule(int i) {
		b = true;
		this.i = i;
	}

	private String lastInput;
	private String lastTranslated;
	protected void action() {
		if (d) {
			d = false;
			ui.setDownloading(true);
			try {
				ui.setLanguages(getTargetLanguages());
				ui.downloadingDone();
			} catch (Exception e) {
				ui.downloadingError(e.toString());
				e.printStackTrace();
			}
			ui.setDownloading(false);
			return;
		}
		String s = ui.getText();
		if (r && lastInput != null && lastInput.equals(s)) {
			r = false;
			if (lastTranslated != null) ui.setText(lastTranslated);
			return;
		}
		if (lastInput != null && lastInput.equals(s) && lastTranslated != null) return;
		lastInput = s;
		ui.sync();
		if (s == null || s.trim().length() == 0) return;
		ui.setTranslating(true);
		String from = ui.getFromLang();
		String to = ui.getToLang();
		String req = proxyRequest("/api/translate/?engine=google&from=" + from
				+ "&to=" + to + "&text=" + Translate.encodeURL(s));
	    try {
			String r = Translate.get(req);
			if (r.startsWith("{")) {
				JSONObject j = JSONObject.parseObject(r);
				if (j.has("translated-text")) {
					r = j.getString("translated-text");
				} else {
					r = j.getString("translated_text");
				}
			}
			lastTranslated = r;
			ui.setText(r);
			ui.sync();
		} catch (Throwable e) {
			lastTranslated = null;
			ui.setText("Error!");
			ui.sync();
			ui.msg("Translation failed\n" + e.toString());
		}
		ui.setTranslating(false);
		Translate.save();
	}
	static String proxyRequest(String path) {
		return Translate.proxyUrl + Translate.encodeURL("https://simplytranslate.org" + path);
	}

	private String[][] getTargetLanguages() throws Exception {
		String body = Translate.get(proxyRequest("/api/target_languages/?engine=google"));
		JSONObject languages = JSONObject.parseObject(body);
		String[][] result = new String[languages.size()][2];
		if (result.length == 0) throw new Exception("Empty language list");
		int index = 0;
		for (Enumeration en = languages.keys(); en.hasMoreElements(); ) {
			String code = (String) en.nextElement();
			String name = languages.getString(code);
			for (int i = 0; i < Translate.LANGUAGES.length; i++) {
				if (Translate.LANGUAGES[i][0].equalsIgnoreCase(code)) {
					name = Translate.LANGUAGES[i][1];
					break;
				}
			}
			result[index++] = new String[] { code, name };
		}
		return result;
	}

	public void clearLastInput() {
		lastInput = null;
	}

}
