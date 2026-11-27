/*
 * Copyright (c) 2021-2026 Arman Jussupgaliyev
 */

import java.io.IOException;

import javax.microedition.lcdui.*;

//#ifndef NO_NOKIAUI
import com.nokia.mid.ui.Clipboard;
//#endif

public class TranslateLCDUI implements Runnable, ITranslateUI, CommandListener, ItemCommandListener, ItemStateListener {

	private Display display;
	private Form mainForm;
	
	private static final Command exitCmd = new Command("Exit", Command.EXIT, 1);
	private static final Command translateCmd = new Command("Translate", Command.OK, 3);
	private static final Command reverseCmd = new Command("Reverse", Command.SCREEN, 5);
	private static final Command aboutCmd = new Command("About", Command.SCREEN, 7);
	private static final Command clearLangsCmd = new Command("Refresh languages", Command.SCREEN, 8);
	
	private static final Command setLangInCmd = new Command("Change", Command.OK, 1);
	private static final Command setLangOutCmd = new Command("Change", Command.OK, 1);
	
//#ifndef NO_NOKIAUI
	private static final Command copyCmd = new Command("Copy", Command.ITEM, 2);
	private static final Command pasteCmd = new Command("Paste", Command.ITEM, 3);
//#endif
	
	private static final Command listDoneCmd = new Command("Done", Command.OK, 1);
	
	private static final Command backCmd = new Command("Back", Command.BACK, 1);
	
	private static final Command hyperlinkCmd = new Command("Open", Command.ITEM, 2);
	
//#ifndef NO_NOKIAUI
	private static boolean clipboard;
//#endif

	private TranslateThread translateThread = new TranslateThread(this);

	private boolean exiting;
	private TextField inField;
	private TextField outField;
	private List listLangIn;
	private List listLangOut;
	private StringItem setLangInBtn;
	private StringItem setLangOutBtn;
	
	private String from;
	private String to;
	private String inputText;
	
	public TranslateLCDUI() {
		new Thread(this).start();
	}

	public void run() {
		display = Display.getDisplay(Translate.midlet);

//#ifndef NO_NOKIAUI
		clipboard = false;
		try {
			if (System.getProperty("com.nokia.mid.ui.version") != null) {
				Class.forName("com.nokia.mid.ui.Clipboard");
				clipboard = true;
			}
		} catch (Throwable ignored) {}
//#endif
		
		listLangIn = new List("Input language", List.EXCLUSIVE);
		listLangOut = new List("Output language", List.EXCLUSIVE);
		listLangIn.addCommand(listDoneCmd);
		listLangOut.addCommand(listDoneCmd);
		listLangIn.setCommandListener(this);
		listLangOut.setCommandListener(this);
		
		updateLangs();
		
		
		mainForm = new Form("15pmm01 Translate");
		mainForm.addCommand(translateCmd);
		mainForm.addCommand(exitCmd);
		mainForm.addCommand(aboutCmd);
		mainForm.addCommand(reverseCmd);
		mainForm.addCommand(clearLangsCmd);
		mainForm.setCommandListener(this);
		mainForm.setItemStateListener(this);
		
		mainForm.append(inField = new TextField("Input", "", 500, TextField.ANY));
		inField.setItemCommandListener(this);
//#ifndef NO_NOKIAUI
		if (clipboard) {
			inField.addCommand(copyCmd);
			inField.addCommand(pasteCmd);
		}
//#endif
		
		mainForm.append(outField = new TextField("Output", "", 2000, TextField.ANY | TextField.UNEDITABLE));
		outField.setItemCommandListener(this);
//#ifndef NO_NOKIAUI
		if (clipboard) {
			outField.addCommand(copyCmd);
		}
//#endif
		
		mainForm.append(setLangInBtn = new StringItem("", "", StringItem.BUTTON));
		setLangInBtn.setText("In: " + Translate.langs[listLangIn.getSelectedIndex()][1]);
		setLangInBtn.setLayout(Item.LAYOUT_NEWLINE_BEFORE);
		setLangInBtn.setDefaultCommand(setLangInCmd);
		setLangInBtn.setItemCommandListener(this);
		StringItem reverseButton = new StringItem(null, "<>", StringItem.BUTTON);
		reverseButton.setLayout(Item.LAYOUT_CENTER);
		reverseButton.setDefaultCommand(reverseCmd);
		reverseButton.setItemCommandListener(this);
		mainForm.append(reverseButton);

		mainForm.append(setLangOutBtn = new StringItem("", "", StringItem.BUTTON));
		setLangOutBtn.setText("Out: " + Translate.langs[listLangOut.getSelectedIndex()][1]);
		setLangOutBtn.setLayout(Item.LAYOUT_NEWLINE_AFTER);
		setLangOutBtn.setDefaultCommand(setLangOutCmd);
		setLangOutBtn.setItemCommandListener(this);
		display.setCurrent(mainForm);
		translateThread.start();
		if (Translate.needDownload()) {
			translateThread.setDownload();
			translateThread.now();
		}
	}

	public String getText() {
		if (inputText == null) {
			inputText = inField.getString();
		}
		return inputText;
	}

	public void setText(String s) {
		outField.setString(s.length() <= outField.getMaxSize() ? s : s.substring(0, outField.getMaxSize()));
	}

	public String getFromLang() {
		return from;
	}

	public String getToLang() {
		return to;
	}

	public void sync() {
		// по идее не нужна
	}

	public void msg(String s) {
		Alert a = new Alert("", "", null, null);
		a.setString(s);
		display.setCurrent(a);
	}

	public boolean running() {
		return !exiting;
	}

	public void exit() {
		exiting = true;
		translateThread.interrupt();
		Translate.midlet.notifyDestroyed();
	}

	public void itemStateChanged(Item item) {
		if (item == inField) {
			inputText = inField.getString();
			if (inputText.trim().length() == 0)
				return;
			translateThread.schedule();
		}
	}

	public void commandAction(Command c, Displayable d) {
		if (c == translateCmd) {
			inputText = inField.getString();
			translateThread.now();
			return;
		}
		if (c == listDoneCmd) {
			Translate.setSelected(listLangIn.getSelectedIndex(), listLangOut.getSelectedIndex());
			from = Translate.langs[Translate.getFromIndex()][0];
			to = Translate.langs[Translate.getToIndex()][0];
			setLangInBtn.setText("In: " + Translate.langs[Translate.getFromIndex()][1]);
			setLangOutBtn.setText("Out: " + Translate.langs[Translate.getToIndex()][1]);
			translateThread.clearLastInput();
			Translate.save();
			display.setCurrent(mainForm);
			return;
		}
		if (c == exitCmd) {
			exit();
			return;
		}
		if (c == aboutCmd) {
			Form f = new Form("About");
			f.addCommand(backCmd);
			f.setCommandListener(this);
			StringItem s;
			try {
				f.append(new ImageItem(null, Image.createImage("/icon.png"), Item.LAYOUT_LEFT, null));
				s = new StringItem(null, "15pmm01 Translate " + Translate.version);
				s.setFont(Font.getFont(0, 0, Font.SIZE_LARGE));
				s.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_VCENTER);
				f.append(s);
			} catch (IOException ignored) {}
			s = new StringItem(null, "Uses Microsoft Translator");
			s.setFont(Font.getDefaultFont());
			s.setLayout(Item.LAYOUT_NEWLINE_BEFORE | Item.LAYOUT_NEWLINE_AFTER | Item.LAYOUT_LEFT);
			f.append(s);
			s = new StringItem("15pmm01 edition by", "Petar Marinov");
			s.setLayout(Item.LAYOUT_NEWLINE_BEFORE | Item.LAYOUT_NEWLINE_AFTER | Item.LAYOUT_LEFT);
			f.append(s);
			s = new StringItem(null, "Made with AI assistance.");
			s.setLayout(Item.LAYOUT_NEWLINE_BEFORE | Item.LAYOUT_NEWLINE_AFTER | Item.LAYOUT_LEFT);
			f.append(s);
			appendAboutLink(f, "Website", "http://15pmm01.com/");
			appendAboutLink(f, "GitHub", "https://github.com/15pmm01");
			s = new StringItem("Original nnproject app by", "shinovon (Arman Jussupgaliyev)");
			s.setLayout(Item.LAYOUT_NEWLINE_BEFORE | Item.LAYOUT_NEWLINE_AFTER | Item.LAYOUT_LEFT);
			f.append(s);
			appendAboutLink(f, "Original project", "http://nnproject.cc/bingt/");
			display.setCurrent(f);
			return;
		}
		if (c == clearLangsCmd) {
			Translate.deleteAllLangs();
			translateThread.setDownload();
			translateThread.now();
			display.setCurrent(mainForm);
			return;
		}
		if (c == backCmd) {
			display.setCurrent(mainForm);
			return;
		}
		if (c == reverseCmd) {
			reverseTranslation();
		}
	}

	private void reverseTranslation() {
		String reversedText = outField.getString();
		if (reversedText.length() > inField.getMaxSize()) {
			msg("The translation is too long to use as input.");
			return;
		}
		int oldFrom = listLangIn.getSelectedIndex();
		int oldTo = listLangOut.getSelectedIndex();
		listLangIn.setSelectedIndex(oldTo, true);
		listLangOut.setSelectedIndex(oldFrom, true);
		Translate.setSelected(oldTo, oldFrom);
		translateThread.clearLastInput();
		from = Translate.langs[oldTo][0];
		to = Translate.langs[oldFrom][0];
		inField.setString(reversedText);
		inputText = reversedText;
		outField.setString("");
		setLangInBtn.setText("In: " + Translate.langs[oldTo][1]);
		setLangOutBtn.setText("Out: " + Translate.langs[oldFrom][1]);
		translateThread.schedule();
	}

	private void appendAboutLink(Form form, String label, String url) {
		StringItem link = new StringItem(label, url, Item.HYPERLINK);
		link.setLayout(Item.LAYOUT_NEWLINE_BEFORE | Item.LAYOUT_NEWLINE_AFTER | Item.LAYOUT_LEFT);
		link.setDefaultCommand(hyperlinkCmd);
		link.setItemCommandListener(this);
		form.append(link);
	}

	public void commandAction(Command c, Item item) {
		if (c == reverseCmd) {
			reverseTranslation();
			return;
		}
		if (c == setLangInCmd) {
			display.setCurrent(listLangIn);
			return;
		}
		if (c == setLangOutCmd) {
			display.setCurrent(listLangOut);
			return;
		}
		if (c == hyperlinkCmd) {
			try {
				if (Translate.midlet.platformRequest(((StringItem) item).getText()))
					Translate.midlet.notifyDestroyed();
			} catch (Exception ignored) {}
			return;
		}
//#ifndef NO_NOKIAUI
		if (!clipboard) return;
		if (c == copyCmd) {
			try {
				clipboard((TextField) item, true);
			} catch (Throwable ignored) {}
			return;
		}
		if (c == pasteCmd) {
			try {
				clipboard((TextField) item, false);
			} catch (Throwable ignored) {}
			return;
		}
//#endif
	}
	
//#ifndef NO_NOKIAUI
	private static void clipboard(TextField item, boolean b) {
		if (!clipboard) return;
		if (b) {
			String s = ((TextField)item).getString();
			try {
				Clipboard.copyToClipboard(s);
			} catch (Throwable ignored) {}
			return;
		}
		try {
			((TextField)item).setString(Clipboard.copyFromClipboard());
		} catch (Throwable ignored) {}
	}
//#endif
	
	private void updateLangs() {
		listLangIn.deleteAll();
		listLangOut.deleteAll();
		String[] a = Translate.langNames;
		for (int i = 0; i < a.length; i++) {
			listLangIn.append(a[i], null);
			listLangOut.append(a[i], null);
		}
		listLangIn.setSelectedIndex(Translate.getFromIndex(), true);
		listLangOut.setSelectedIndex(Translate.getToIndex(), true);
		from = Translate.langs[Translate.getFromIndex()][0];
		to = Translate.langs[Translate.getToIndex()][0];
	}

	public void setDownloading(boolean b) {
		mainForm.setTicker(b ? new Ticker("Loading languages...") : null);
	}

	public void downloadingError(String s) {
		Alert a = new Alert("Downloading error");
		a.setType(AlertType.ERROR);
		a.setString(s);
		a.setTimeout(3000);
		display.setCurrent(a, mainForm);
	}

	public void setLanguages(String[][] l) {
		Translate.setSelected(listLangIn.getSelectedIndex(), listLangOut.getSelectedIndex());
		Translate.setDownloaded(l);
		Translate.updateLangs();
		updateLangs();
		Translate.save();
	}

	public void downloadingDone() {
		
	}

	public void setTranslating(boolean b) {
		mainForm.setTicker(b ? new Ticker("Translating..") : null);
	}
	
}
