package com.attendance.gui;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.printing.PDFPageable;
import org.apache.pdfbox.rendering.PDFRenderer;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.awt.print.PrinterJob;
import javax.print.attribute.HashPrintRequestAttributeSet;
import javax.print.attribute.PrintRequestAttributeSet;
import javax.print.attribute.standard.JobName;
import javax.print.attribute.standard.OrientationRequested;
import javax.print.attribute.standard.Sides;
import java.io.File;
import java.util.Locale;

public class PdfPreviewDialog extends JDialog {
    private File pdfFile;
    private JPanel pnlContent;
    private JLabel lblPage;
    private int currentPageIndex = 0;
    private int totalPages = 0;
    private double zoomFactor = 0.5; // Default zoom at 50%
    private java.util.List<BufferedImage> masterImages = new java.util.ArrayList<>();
    private JLabel lblPageInfo;

    public PdfPreviewDialog(JFrame parent, File pdfFile) {
        super(parent, "Preview", true);
        this.pdfFile = pdfFile;

        setSize(1000, 850);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        // Header with Print and Zoom/Nav
        JPanel pnlHeader = UITheme.createHeaderPanel("Preview");
        
        // Toolbar for Zoom and Navigation
        JPanel pnlToolbar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        pnlToolbar.setBackground(UITheme.BG_MAIN);

        Dimension navBtnSize = new Dimension(45, 32);

        JButton btnZoomOut = new JButton("-");
        UITheme.applySecondaryButton(btnZoomOut);
        btnZoomOut.setFont(new Font("Arial", Font.BOLD, 14));
        btnZoomOut.setBorder(BorderFactory.createCompoundBorder(
            new UITheme.RoundedBorder(16, UITheme.BORDER_COLOR),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        btnZoomOut.setPreferredSize(navBtnSize);
        
        JButton btnZoomIn = new JButton("+");
        UITheme.applySecondaryButton(btnZoomIn);
        btnZoomIn.setFont(new Font("Arial", Font.BOLD, 14));
        btnZoomIn.setBorder(BorderFactory.createCompoundBorder(
            new UITheme.RoundedBorder(16, UITheme.BORDER_COLOR),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        btnZoomIn.setPreferredSize(navBtnSize);

        JButton btnPrev = new JButton("<");
        UITheme.applySecondaryButton(btnPrev);
        btnPrev.setFont(new Font("Arial", Font.BOLD, 14));
        btnPrev.setBorder(BorderFactory.createCompoundBorder(
            new UITheme.RoundedBorder(16, UITheme.BORDER_COLOR),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        btnPrev.setPreferredSize(navBtnSize);

        lblPageInfo = new JLabel("Page 1 of 1");
        UITheme.applyLabelStyle(lblPageInfo);

        JButton btnNext = new JButton(">");
        UITheme.applySecondaryButton(btnNext);
        btnNext.setFont(new Font("Arial", Font.BOLD, 14));
        btnNext.setBorder(BorderFactory.createCompoundBorder(
            new UITheme.RoundedBorder(16, UITheme.BORDER_COLOR),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        btnNext.setPreferredSize(navBtnSize);

        JButton btnHeaderPrint = new JButton("Print Report");
        UITheme.applyPrimaryButton(btnHeaderPrint);
        btnHeaderPrint.setFont(new Font("Inter", Font.BOLD, 12));
        btnHeaderPrint.putClientProperty("FlatLaf.style", 
            "arc: 16; margin: 4,8,4,8; hoverBackground: " + UITheme.toHex(UITheme.ACCENT_HOVER) + "; focusWidth: 0;"
        );
        btnHeaderPrint.setPreferredSize(new Dimension(125, 32));
        
        pnlToolbar.add(btnZoomOut);
        pnlToolbar.add(btnZoomIn);
        pnlToolbar.add(new JSeparator(JSeparator.VERTICAL));
        pnlToolbar.add(btnPrev);
        pnlToolbar.add(lblPageInfo);
        pnlToolbar.add(btnNext);
        pnlToolbar.add(new JSeparator(JSeparator.VERTICAL));
        pnlToolbar.add(btnHeaderPrint);

        pnlHeader.add(pnlToolbar, BorderLayout.EAST);
        add(pnlHeader, BorderLayout.NORTH);

        // Content Area
        pnlContent = new JPanel(new GridBagLayout());
        pnlContent.setBackground(new Color(240, 240, 240));

        lblPage = new JLabel();
        lblPage.setBackground(Color.WHITE);
        lblPage.setOpaque(true);
        lblPage.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 8, 8, new Color(0, 0, 0, 30)),
            BorderFactory.createLineBorder(new Color(180, 180, 180), 1)
        ));

        JScrollPane scrollPane = new JScrollPane(pnlContent);
        scrollPane.setBorder(null);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollPane.getVerticalScrollBar().setUnitIncrement(25);
        add(scrollPane, BorderLayout.CENTER);

        // Panning and Zooming Logic
        MouseAdapter mouseHandler = new MouseAdapter() {
            private Point lastPoint;

            @Override
            public void mousePressed(MouseEvent e) {
                lastPoint = e.getLocationOnScreen();
                setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                setCursor(Cursor.getDefaultCursor());
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                Point currentPoint = e.getLocationOnScreen();
                int dx = lastPoint.x - currentPoint.x;
                int dy = lastPoint.y - currentPoint.y;

                JViewport viewport = scrollPane.getViewport();
                Point viewPos = viewport.getViewPosition();
                viewPos.translate(dx, dy);
                
                // Keep within bounds
                viewPos.x = Math.max(0, Math.min(viewPos.x, pnlContent.getWidth() - viewport.getWidth()));
                viewPos.y = Math.max(0, Math.min(viewPos.y, pnlContent.getHeight() - viewport.getHeight()));
                
                viewport.setViewPosition(viewPos);
                lastPoint = currentPoint;
            }

            @Override
            public void mouseWheelMoved(MouseWheelEvent e) {
                if (e.isControlDown()) {
                    if (e.getWheelRotation() < 0) {
                        zoomFactor += 0.1;
                    } else {
                        if (zoomFactor > 0.3) zoomFactor -= 0.1;
                    }
                    updatePageView();
                } else {
                    // Let the scrollpane handle normal vertical scrolling
                    scrollPane.getVerticalScrollBar().dispatchEvent(e);
                }
            }
        };

        pnlContent.addMouseListener(mouseHandler);
        pnlContent.addMouseMotionListener(mouseHandler);
        pnlContent.addMouseWheelListener(mouseHandler);
        // Do not add to scrollPane to avoid duplicate events

        // Footer
        JPanel pnlFooter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 30, 15));
        pnlFooter.setBackground(UITheme.BG_MAIN);
        pnlFooter.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER_COLOR));

        JButton btnClose = new JButton("Close Preview");
        UITheme.applySecondaryButton(btnClose);
        btnClose.setFont(new Font("Inter", Font.BOLD, 12));
        btnClose.setBorder(BorderFactory.createCompoundBorder(
            new UITheme.RoundedBorder(16, UITheme.BORDER_COLOR),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        btnClose.setPreferredSize(new Dimension(125, 32));
        btnClose.addActionListener(e -> dispose());
        pnlFooter.add(btnClose);
        add(pnlFooter, BorderLayout.SOUTH);

        // Actions
        btnZoomIn.addActionListener(e -> { zoomFactor += 0.1; updatePageView(); });
        btnZoomOut.addActionListener(e -> { if (zoomFactor > 0.3) { zoomFactor -= 0.1; updatePageView(); } });
        btnPrev.addActionListener(e -> { if (currentPageIndex > 0) { currentPageIndex--; updatePageView(); } });
        btnNext.addActionListener(e -> { if (currentPageIndex < totalPages - 1) { currentPageIndex++; updatePageView(); } });
        btnHeaderPrint.addActionListener(e -> printPdf());

        loadPdfAsync();
    }

    private void loadPdfAsync() {
        pnlContent.add(new JLabel("Loading document..."));
        
        SwingWorker<java.util.List<BufferedImage>, Void> worker = new SwingWorker<java.util.List<BufferedImage>, Void>() {
            @Override
            protected java.util.List<BufferedImage> doInBackground() throws Exception {
                java.util.List<BufferedImage> images = new java.util.ArrayList<>();
                try (PDDocument document = PDDocument.load(pdfFile)) {
                    PDFRenderer renderer = new PDFRenderer(document);
                    for (int i = 0; i < document.getNumberOfPages(); i++) {
                        // Render at high DPI for clear zooming
                        images.add(renderer.renderImageWithDPI(i, 150));
                    }
                }
                return images;
            }

            @Override
            protected void done() {
                try {
                    masterImages = get();
                    totalPages = masterImages.size();
                    pnlContent.removeAll();
                    pnlContent.add(lblPage);
                    updatePageView();
                } catch (Exception e) {
                    e.printStackTrace();
                    pnlContent.removeAll();
                    pnlContent.add(new JLabel("Error: " + e.getMessage()));
                }
            }
        };
        worker.execute();
    }

    private void updatePageView() {
        if (masterImages.isEmpty()) return;

        BufferedImage master = masterImages.get(currentPageIndex);
        int w = (int) (master.getWidth() * zoomFactor);
        int h = (int) (master.getHeight() * zoomFactor);

        Image scaled = master.getScaledInstance(w, h, Image.SCALE_SMOOTH);
        lblPage.setIcon(new ImageIcon(scaled));
        
        lblPageInfo.setText(String.format("Page %d of %d (%.0f%%)", currentPageIndex + 1, totalPages, zoomFactor * 100));
        
        pnlContent.revalidate();
        pnlContent.repaint();
    }

    private void printPdf() {
        try (PDDocument document = PDDocument.load(pdfFile)) {
            PrinterJob job = PrinterJob.getPrinterJob();
            
            // Set Pageable
            job.setPageable(new PDFPageable(document));

            // Modern Print Attributes
            PrintRequestAttributeSet attr = new HashPrintRequestAttributeSet();
            attr.add(OrientationRequested.LANDSCAPE); // Attendance reports are usually wide
            attr.add(Sides.ONE_SIDED);
            attr.add(new JobName("Athenaeum Attendance Report", Locale.getDefault()));

            // Use the more modern, feature-rich dialog
            if (job.printDialog(attr)) {
                setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
                try {
                    job.print(attr);
                    JOptionPane.showMessageDialog(this, "Document sent to printer successfully.");
                } finally {
                    setCursor(Cursor.getDefaultCursor());
                }
            }
        } catch (java.awt.print.PrinterAbortException ex) {
            System.out.println("Print job was canceled by user.");
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Print Error: " + ex.getMessage());
        }
    }
}
