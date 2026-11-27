import java.io.IOException;
import java.io.InputStream;

import org.eclipse.ercp.swt.mobile.Command;
import org.eclipse.ercp.swt.mobile.HyperLink;
import org.eclipse.ercp.swt.mobile.MobileShell;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.events.SelectionListener;
import org.eclipse.swt.graphics.Font;
import org.eclipse.swt.graphics.FontData;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.graphics.Rectangle;
import org.eclipse.swt.layout.FillLayout;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Event;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Listener;
import org.eclipse.swt.widgets.ScrollBar;

final class TranslateSWTAbout {
	private final MobileShell parent;
	private final MobileShell about;
	private final Composite viewport;
	private final Composite page;
	private final ScrollBar scrollBar;
	private final HyperLink[] links;
	private Image icon;
	private Font titleFont;

	TranslateSWTAbout(MobileShell parent) {
		this.parent = parent;
		about = new MobileShell(parent.getDisplay(), SWT.NONE, MobileShell.SMALL_STATUS_PANE);
		about.setText("About");
		about.setLayout(new FillLayout());
		viewport = new Composite(about, SWT.V_SCROLL);
		scrollBar = viewport.getVerticalBar();
		page = new Composite(viewport, SWT.NONE);
		page.setLayout(new GridLayout());

		about.addListener(SWT.Dispose, new Listener() {
			public void handleEvent(Event event) {
				if (icon != null) icon.dispose();
				if (titleFont != null) titleFont.dispose();
			}
		});
		addHeader();
		addLabel(page, "Uses Microsoft Translator");
		addLabel(page, "15pmm01 edition by: Petar Marinov");
		addLabel(page, "Made with AI assistance.");
		links = new HyperLink[3];
		links[0] = addLink("Website", "http://15pmm01.com/");
		links[1] = addLink("GitHub", "https://github.com/15pmm01");
		addLabel(page, "Original nnproject app by: shinovon (Arman Jussupgaliyev)");
		links[2] = addLink("Original project", "http://nnproject.cc/bingt/");

		viewport.addListener(SWT.Resize, new Listener() {
			public void handleEvent(Event event) {
				layoutPage();
			}
		});
		scrollBar.addListener(SWT.Selection, new Listener() {
			public void handleEvent(Event event) {
				page.setLocation(0, -scrollBar.getSelection());
			}
		});
		Listener keys = new Listener() {
			public void handleEvent(Event event) {
				if (event.keyCode != SWT.ARROW_UP && event.keyCode != SWT.ARROW_DOWN) return;
				int selected = -1;
				for (int i = 0; i < links.length; i++) {
					if (event.widget == links[i]) selected = i;
				}
				int next = selected + (event.keyCode == SWT.ARROW_UP ? -1 : 1);
				if (next < 0) {
					viewport.forceFocus();
					scrollTo(0);
				} else if (next < links.length) {
					reveal(links[next]);
					links[next].setFocus();
				}
				event.doit = false;
			}
		};
		viewport.addListener(SWT.KeyDown, keys);
		for (int i = 0; i < links.length; i++) links[i].addListener(SWT.KeyDown, keys);

		Command back = new Command(about, Command.EXIT, 1);
		back.setText("Back");
		back.addSelectionListener(new SelectionListener() {
			public void widgetSelected(SelectionEvent event) {
				about.dispose();
				if (!TranslateSWTAbout.this.parent.isDisposed())
					TranslateSWTAbout.this.parent.forceActive();
			}
			public void widgetDefaultSelected(SelectionEvent event) {}
		});
		about.open();
		layoutPage();
		viewport.forceFocus();
		scrollTo(0);
	}

	private void addHeader() {
		Composite header = new Composite(page, SWT.NONE);
		header.setLayoutData(fillingRow());
		GridLayout layout = new GridLayout();
		layout.marginWidth = 0;
		layout.marginHeight = 0;
		header.setLayout(layout);
		InputStream image = TranslateSWTAbout.class.getResourceAsStream("/icon.png");
		if (image != null) {
			try {
				icon = new Image(about.getDisplay(), image);
				new Label(header, SWT.NONE).setImage(icon);
				layout.numColumns = 2;
			} catch (RuntimeException ignored) {
				// The credits remain available if the handset cannot decode the icon.
			} finally {
				try { image.close(); } catch (IOException ignored) {}
			}
		}
		Label title = addLabel(header, "15pmm01 Translate " + Translate.version);
		FontData titleStyle = title.getFont().getFontData()[0];
		titleStyle.setHeight(titleStyle.getHeight() + 3);
		titleFont = new Font(about.getDisplay(), titleStyle);
		title.setFont(titleFont);
	}

	private Label addLabel(Composite parent, String text) {
		Label label = new Label(parent, SWT.WRAP);
		label.setText(text);
		label.setLayoutData(fillingRow());
		return label;
	}

	private HyperLink addLink(String caption, String url) {
		addLabel(page, caption + ":");
		final HyperLink link = new HyperLink(page, SWT.NONE, HyperLink.URL);
		link.setText(url);
		link.setLayoutData(fillingRow());
		link.addListener(SWT.FocusIn, new Listener() {
			public void handleEvent(Event event) {
				reveal(link);
			}
		});
		return link;
	}

	private GridData fillingRow() {
		GridData data = new GridData();
		data.horizontalAlignment = GridData.FILL;
		data.grabExcessHorizontalSpace = true;
		return data;
	}

	private void layoutPage() {
		Rectangle area = viewport.getClientArea();
		if (area.width < 1 || area.height < 1) return;
		int height = Math.max(area.height, page.computeSize(area.width, SWT.DEFAULT).y);
		scrollBar.setValues(scrollBar.getSelection(), 0, height, area.height, 16, area.height);
		page.setBounds(0, -scrollBar.getSelection(), area.width, height);
		page.layout();
	}

	private void reveal(HyperLink link) {
		Rectangle row = link.getBounds();
		int top = scrollBar.getSelection();
		int bottom = top + viewport.getClientArea().height;
		if (row.y < top) scrollTo(row.y);
		else if (row.y + row.height > bottom) scrollTo(top + row.y + row.height - bottom);
	}

	private void scrollTo(int top) {
		scrollBar.setSelection(top);
		page.setLocation(0, -scrollBar.getSelection());
	}
}
