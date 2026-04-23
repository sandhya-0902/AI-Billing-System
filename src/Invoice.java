import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.ArrayList;

public class Invoice extends JPanel {

	// ── Fields ──────────────────────────────────────────
	private JTextField name;
	private JTextField pID;
	private JTextField pQuan;
	private JTable items;
	private JTextField UnitPrice;
	JLabel lblName;
	JLabel error;
	JLabel lblSuggest;
	JLabel lblAiPrice;
	static int invo = 1;
	DefaultTableModel dtm;
	Object data[];
	JComboBox<String> cType;
	ArrayList<String> comp = new ArrayList<String>();
	private JTextField dField;
	long total = 0;
	JLabel gtotal;

	// ── Color Palette ────────────────────────────────────
	static final Color BG_DARK      = new Color(10, 14, 23);
	static final Color BG_CARD      = new Color(18, 24, 38);
	static final Color BG_INPUT     = new Color(26, 34, 52);
	static final Color ACCENT       = new Color(99, 179, 237);
	static final Color ACCENT2      = new Color(129, 230, 217);
	static final Color SUCCESS      = new Color(72, 199, 142);
	static final Color DANGER       = new Color(252, 129, 129);
	static final Color TEXT_PRIMARY = new Color(237, 242, 247);
	static final Color TEXT_MUTED   = new Color(113, 128, 150);
	static final Color BORDER_COLOR = new Color(45, 57, 82);
	static final Color AI_BLUE      = new Color(99, 179, 237);
	static final Color AI_GREEN     = new Color(72, 199, 142);

	// ── Fonts ────────────────────────────────────────────
	static final Font FONT_TITLE  = new Font("Segoe UI", Font.BOLD, 22);
	static final Font FONT_LABEL  = new Font("Segoe UI", Font.BOLD, 12);
	static final Font FONT_INPUT  = new Font("Segoe UI", Font.PLAIN, 13);
	static final Font FONT_BTN    = new Font("Segoe UI", Font.BOLD, 12);
	static final Font FONT_SMALL  = new Font("Segoe UI", Font.ITALIC, 11);
	static final Font FONT_TOTAL  = new Font("Segoe UI", Font.BOLD, 18);
	static final Font FONT_TABLE  = new Font("Segoe UI", Font.PLAIN, 12);

	public Invoice() {
		setLayout(null);
		setBackground(BG_DARK);
		setPreferredSize(new Dimension(900, 620));

		// ── Header Bar ───────────────────────────────────
		JPanel header = new JPanel(null);
		header.setBounds(0, 0, 900, 64);
		header.setBackground(BG_CARD);
		header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR));
		add(header);

		JLabel titleIcon = new JLabel("◈");
		titleIcon.setFont(new Font("Segoe UI", Font.BOLD, 24));
		titleIcon.setForeground(ACCENT);
		titleIcon.setBounds(20, 16, 36, 32);
		header.add(titleIcon);

		JLabel titleLabel = new JLabel("SMART BILLING SYSTEM");
		titleLabel.setFont(FONT_TITLE);
		titleLabel.setForeground(TEXT_PRIMARY);
		titleLabel.setBounds(58, 18, 320, 28);
		header.add(titleLabel);

		JLabel aiTag = new JLabel("  AI POWERED  ");
		aiTag.setFont(new Font("Segoe UI", Font.BOLD, 10));
		aiTag.setForeground(BG_DARK);
		aiTag.setBackground(ACCENT);
		aiTag.setOpaque(true);
		aiTag.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
		aiTag.setBounds(380, 22, 100, 20);
		header.add(aiTag);

		// ── LEFT PANEL: Input Form ────────────────────────
		JPanel leftCard = createCard(16, 80, 310, 520);
		add(leftCard);

		JLabel secLabel1 = sectionLabel("CUSTOMER INFO");
		secLabel1.setBounds(16, 14, 200, 16);
		leftCard.add(secLabel1);

		JLabel lblCustomer = fieldLabel("Customer Type");
		lblCustomer.setBounds(16, 38, 140, 16);
		leftCard.add(lblCustomer);

		cType = new JComboBox<String>();
		styleCombo(cType);
		cType.setBounds(16, 56, 270, 34);
		cType.addItem("Walk-in Customer");
		cType.addItem("Company / Named Customer");
		cType.setSelectedIndex(1);
		leftCard.add(cType);

		lblName = fieldLabel("Customer Name");
		lblName.setBounds(16, 100, 140, 16);
		leftCard.add(lblName);

		name = styledField();
		name.setBounds(16, 118, 270, 34);
		leftCard.add(name);

		cType.addItemListener(e -> {
			boolean show = cType.getSelectedIndex() == 1;
			lblName.setVisible(show);
			name.setVisible(show);
		});

		// Divider
		JSeparator sep1 = new JSeparator();
		sep1.setForeground(BORDER_COLOR);
		sep1.setBounds(16, 164, 270, 1);
		leftCard.add(sep1);

		JLabel secLabel2 = sectionLabel("PRODUCT ENTRY");
		secLabel2.setBounds(16, 174, 200, 16);
		leftCard.add(secLabel2);

		JLabel lblPID = fieldLabel("Product ID");
		lblPID.setBounds(16, 198, 140, 16);
		leftCard.add(lblPID);

		pID = styledField();
		pID.setBounds(16, 216, 270, 34);
		leftCard.add(pID);

		// AI suggestion labels
		lblSuggest = new JLabel("");
		lblSuggest.setFont(FONT_SMALL);
		lblSuggest.setForeground(AI_GREEN);
		lblSuggest.setBounds(16, 252, 270, 16);
		leftCard.add(lblSuggest);

		JLabel lblUP = fieldLabel("Unit Price (Rs.)");
		lblUP.setBounds(16, 272, 140, 16);
		leftCard.add(lblUP);

		UnitPrice = styledField();
		UnitPrice.setBounds(16, 290, 270, 34);
		leftCard.add(UnitPrice);

		lblAiPrice = new JLabel("");
		lblAiPrice.setFont(FONT_SMALL);
		lblAiPrice.setForeground(AI_BLUE);
		lblAiPrice.setBounds(16, 326, 270, 16);
		leftCard.add(lblAiPrice);

		JLabel lblQuan = fieldLabel("Quantity");
		lblQuan.setBounds(16, 346, 140, 16);
		leftCard.add(lblQuan);

		pQuan = styledField();
		pQuan.setBounds(16, 364, 270, 34);
		leftCard.add(pQuan);

		// Error label
		error = new JLabel("");
		error.setFont(FONT_SMALL);
		error.setForeground(DANGER);
		error.setBounds(16, 402, 270, 16);
		leftCard.add(error);

		// ADD button
		JButton btnAdd = accentButton("＋  ADD ITEM", ACCENT);
		btnAdd.setBounds(16, 420, 270, 38);
		leftCard.add(btnAdd);

		btnAdd.addActionListener(e -> {
			if (UnitPrice.getText().equals("") || pQuan.getText().equals("") || pID.getText().equals("")) {
				error.setText("⚠ Please fill all fields");
				return;
			} else error.setText("");
			long up, fp, q;
			String id, detail = "";
			up = Long.parseLong(UnitPrice.getText().trim());
			q  = Long.parseLong(pQuan.getText().trim());
			id = pID.getText().trim();
			UnitPrice.setText(""); pQuan.setText(""); pID.setText("");
			lblSuggest.setText(""); lblAiPrice.setText("");
			fp = (up * q);
			detail = DB.searchPDetail(id, (int) q);
			String str[] = detail.split("%");
			detail = str[0];
			if (detail.equals("nill")) { error.setText("⚠ Invalid product ID!"); return; }
			else if (detail.equals("item is out of stock")) { error.setText("⚠ Out of stock!"); return; }
			else { error.setText(""); comp.add(str[1]); }
			dtm.addRow(new Object[]{id, detail, up, q, fp});
			total += fp;
			gtotal.setText("Rs. " + total);
		});

		// AI key listener
		pID.addKeyListener(new KeyAdapter() {
			@Override
			public void keyReleased(KeyEvent e) {
				String typed = pID.getText().trim();
				if (typed.length() >= 1) {
					ArrayList<String> suggestions = DB.autoComplete(typed);
					if (!suggestions.isEmpty())
						lblSuggest.setText("💡 " + String.join("  |  ", suggestions));
					else
						lblSuggest.setText("");
					double suggested = DB.suggestPrice(typed);
					if (suggested > 0) {
						lblAiPrice.setText("🤖 AI Price: Rs." + suggested);
						if (UnitPrice.getText().trim().isEmpty())
							UnitPrice.setText(String.valueOf((long) suggested));
					} else lblAiPrice.setText("");
				} else { lblSuggest.setText(""); lblAiPrice.setText(""); }
			}
		});

		// ── RIGHT PANEL: Table ────────────────────────────
		JPanel rightCard = createCard(340, 80, 548, 440);
		add(rightCard);

		JLabel secLabel3 = sectionLabel("INVOICE ITEMS");
		secLabel3.setBounds(16, 14, 200, 16);
		rightCard.add(secLabel3);

		String[] header2 = {"Product ID", "Item Details", "Unit Price", "Quantity", "Final Price"};
		dtm = new DefaultTableModel(header2, 0) {
			public boolean isCellEditable(int r, int c) { return false; }
		};
		items = new JTable(dtm);
		items.setBackground(BG_INPUT);
		items.setForeground(TEXT_PRIMARY);
		items.setFont(FONT_TABLE);
		items.setRowHeight(32);
		items.setShowGrid(false);
		items.setIntercellSpacing(new Dimension(0, 1));
		items.setSelectionBackground(new Color(99, 179, 237, 60));
		items.setSelectionForeground(TEXT_PRIMARY);

		JTableHeader th = items.getTableHeader();
		th.setBackground(new Color(30, 42, 64));
		th.setForeground(ACCENT);
		th.setFont(new Font("Segoe UI", Font.BOLD, 11));
		th.setBorder(BorderFactory.createEmptyBorder());
		th.setPreferredSize(new Dimension(0, 36));

		// Center-align all columns
		DefaultTableCellRenderer center = new DefaultTableCellRenderer();
		center.setHorizontalAlignment(JLabel.CENTER);
		center.setBackground(BG_INPUT);
		center.setForeground(TEXT_PRIMARY);
		for (int i = 0; i < header2.length; i++)
			items.getColumnModel().getColumn(i).setCellRenderer(center);

		JScrollPane sp = new JScrollPane(items);
		sp.setBounds(16, 36, 512, 330);
		sp.setBackground(BG_INPUT);
		sp.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
		sp.getViewport().setBackground(BG_INPUT);
		rightCard.add(sp);

		// ── BOTTOM BAR ────────────────────────────────────
		JPanel bottomCard = createCard(340, 534, 548, 66);
		add(bottomCard);

		JLabel totalLabel = new JLabel("GRAND TOTAL");
		totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
		totalLabel.setForeground(TEXT_MUTED);
		totalLabel.setBounds(16, 12, 120, 16);
		bottomCard.add(totalLabel);

		gtotal = new JLabel("Rs. 0");
		gtotal.setFont(FONT_TOTAL);
		gtotal.setForeground(ACCENT2);
		gtotal.setBounds(16, 30, 200, 24);
		bottomCard.add(gtotal);

		// PRINT button
		JButton btnPrint = accentButton("🖨  PRINT INVOICE", SUCCESS);
		btnPrint.setBounds(330, 10, 200, 44);
		bottomCard.add(btnPrint);

		btnPrint.addActionListener(e -> {
			int x = 0;
			String n = "";
			if (cType.getSelectedIndex() == 1) n = name.getText().trim();
			data = new Object[dtm.getColumnCount() * dtm.getRowCount()];
			for (int row = 0; row < dtm.getRowCount(); row++)
				for (int col = 0; col < dtm.getColumnCount(); col++) {
					data[x] = items.getValueAt(row, col); x++;
				}
			pdfGenerator.makePdf(data, total, invo);
			invo++;
			DB.addSaleToDB(data, comp, n);
		});

		// ── DELETE + AI PANEL ─────────────────────────────
		JPanel actionCard = createCard(16, 614, 870, 66);
		add(actionCard);

		JLabel delLabel = fieldLabel("Delete by Product ID");
		delLabel.setBounds(16, 10, 180, 16);
		actionCard.add(delLabel);

		dField = styledField();
		dField.setBounds(16, 28, 160, 32);
		actionCard.add(dField);

		JButton delbutton = accentButton("✕  DELETE", DANGER);
		delbutton.setBounds(186, 28, 110, 32);
		actionCard.add(delbutton);

		delbutton.addActionListener(e -> {
			String df = dField.getText().trim();
			for (int row = 0; row < dtm.getRowCount(); row++) {
				if (items.getValueAt(row, 0).equals(df)) {
					long q = (long) items.getValueAt(row, 3);
					String i = (String) items.getValueAt(row, 1);
					DB.updateProduct(i, (int) q);
					total -= (long) items.getValueAt(row, 4);
					dtm.removeRow(row);
					gtotal.setText("Rs. " + total);
					dField.setText("");
					break;
				}
			}
		});

		// AI Insights button
		JButton btnAI = accentButton("🤖  AI INSIGHTS", new Color(129, 140, 248));
		btnAI.setBounds(680, 14, 172, 38);
		actionCard.add(btnAI);

		btnAI.addActionListener(e -> {
			ArrayList<String> alerts = DB.getLowStockAlerts();
			String report = DB.getInsightsReport();
			StringBuilder full = new StringBuilder();
			if (!alerts.isEmpty()) {
				full.append("🚨 LOW STOCK ALERTS:\n");
				for (String a : alerts) full.append(a).append("\n");
				full.append("\n");
			}
			full.append(report);
			JTextArea ta = new JTextArea(full.toString());
			ta.setFont(new Font("Monospaced", Font.PLAIN, 12));
			ta.setEditable(false);
			ta.setBackground(BG_CARD);
			ta.setForeground(TEXT_PRIMARY);
			ta.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
			JScrollPane scrollPane = new JScrollPane(ta);
			scrollPane.setPreferredSize(new Dimension(460, 380));
			scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
			JOptionPane.showMessageDialog(null, scrollPane,
					"🤖 AI Sales Insights", JOptionPane.INFORMATION_MESSAGE);
		});

		// ── Startup AI Alert ──────────────────────────────
		ArrayList<String> startupAlerts = DB.getLowStockAlerts();
		if (!startupAlerts.isEmpty()) {
			StringBuilder alertMsg = new StringBuilder("🤖 AI Stock Intelligence Alert\n\n");
			for (String a : startupAlerts) alertMsg.append(a).append("\n");
			JOptionPane.showMessageDialog(null, alertMsg.toString(),
					"AI Smart Alert", JOptionPane.WARNING_MESSAGE);
		}
	}

	// ── Helper: Create dark card panel ───────────────────
	private JPanel createCard(int x, int y, int w, int h) {
		JPanel card = new JPanel(null);
		card.setBounds(x, y, w, h);
		card.setBackground(BG_CARD);
		card.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(BORDER_COLOR, 1),
				BorderFactory.createEmptyBorder(0, 0, 0, 0)
		));
		return card;
	}

	// ── Helper: Section label ─────────────────────────────
	private JLabel sectionLabel(String text) {
		JLabel l = new JLabel(text);
		l.setFont(new Font("Segoe UI", Font.BOLD, 10));
		l.setForeground(TEXT_MUTED);
		return l;
	}

	// ── Helper: Field label ───────────────────────────────
	private JLabel fieldLabel(String text) {
		JLabel l = new JLabel(text);
		l.setFont(FONT_LABEL);
		l.setForeground(TEXT_PRIMARY);
		return l;
	}

	// ── Helper: Styled text field ─────────────────────────
	private JTextField styledField() {
		JTextField f = new JTextField();
		f.setFont(FONT_INPUT);
		f.setBackground(BG_INPUT);
		f.setForeground(TEXT_PRIMARY);
		f.setCaretColor(ACCENT);
		f.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(BORDER_COLOR, 1),
				BorderFactory.createEmptyBorder(4, 10, 4, 10)
		));
		f.addFocusListener(new FocusAdapter() {
			public void focusGained(FocusEvent e) {
				f.setBorder(BorderFactory.createCompoundBorder(
						BorderFactory.createLineBorder(ACCENT, 1),
						BorderFactory.createEmptyBorder(4, 10, 4, 10)
				));
			}
			public void focusLost(FocusEvent e) {
				f.setBorder(BorderFactory.createCompoundBorder(
						BorderFactory.createLineBorder(BORDER_COLOR, 1),
						BorderFactory.createEmptyBorder(4, 10, 4, 10)
				));
			}
		});
		return f;
	}

	// ── Helper: Styled combo box ──────────────────────────
	private void styleCombo(JComboBox<String> c) {
		c.setFont(FONT_INPUT);
		c.setBackground(BG_INPUT);
		c.setForeground(TEXT_PRIMARY);
		c.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
	}

	// ── Helper: Accent button ─────────────────────────────
	private JButton accentButton(String text, Color color) {
		JButton btn = new JButton(text);
		btn.setFont(FONT_BTN);
		btn.setBackground(color);
		btn.setForeground(Color.WHITE);
		btn.setBorderPainted(false);
		btn.setFocusPainted(false);
		btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		btn.addMouseListener(new MouseAdapter() {
			public void mouseEntered(MouseEvent e) {
				btn.setBackground(color.brighter());
			}
			public void mouseExited(MouseEvent e) {
				btn.setBackground(color);
			}
		});
		return btn;
	}
}