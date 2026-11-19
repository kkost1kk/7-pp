import javax.swing.*;
import java.awt.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Random;

public class Main {
    private static final int SIZE = 60;
    private static final int DELAY = 25;

    public static void main(String[] args) {
        int[] data = new int[SIZE];
        Random random = new Random();
        int max = 0;
        for (int i = 0; i < SIZE; ++i) {
            data[i] = random.nextInt(480) + 20;
            if (data[i] > max) {
                max = data[i];
            }
        }
        final int maxVal = max;
        SwingUtilities.invokeLater(() -> {
            SortFrame quickFrame = new SortFrame("QuickSort", Arrays.copyOf(data, SIZE), maxVal, 50, 100);
            SortFrame mergeFrame = new SortFrame("Merge Sort", Arrays.copyOf(data, SIZE), maxVal, 470, 100);
            SortFrame insertionFrame = new SortFrame("Insertion Sort", Arrays.copyOf(data, SIZE), maxVal, 890, 100);
            new Thread(() -> startQuickSort(quickFrame)).start();
            new Thread(() -> startMergeSort(mergeFrame)).start();
            new Thread(() -> startInsertionSort(insertionFrame)).start();
        });
    }

    private static void startQuickSort(SortFrame frame) {
        frame.recordStart();
        quickSort(frame, 0, frame.arr.length - 1);
        frame.recordEnd();
    }

    private static void quickSort(SortFrame frame, int low, int high) {
        if (low < high) {
            int pi = partition(frame, low, high);
            quickSort(frame, low, pi - 1);
            quickSort(frame, pi + 1, high);
        }
    }

    private static int partition(SortFrame frame, int low, int high) {
        int pivot = frame.arr[high];
        int i = low - 1;
        for (int j = low; j < high; ++j) {
            frame.updateView(j, high);
            if (frame.arr[j] <= pivot) {
                ++i;
                int temp = frame.arr[i];
                frame.arr[i] = frame.arr[j];
                frame.arr[j] = temp;
                frame.updateView(i, j);
            }
        }
        int temp = frame.arr[i + 1];
        frame.arr[i + 1] = frame.arr[high];
        frame.arr[high] = temp;
        frame.updateView(i + 1, high);
        return i + 1;
    }
    private static void startMergeSort(SortFrame frame) {
        frame.recordStart();
        mergeSort(frame, 0, frame.arr.length - 1);
        frame.recordEnd();
    }
    private static void mergeSort(SortFrame frame, int left, int right) {
        if (left < right) {
            int mid = left + (right - left) / 2;
            mergeSort(frame, left, mid);
            mergeSort(frame, mid + 1, right);
            merge(frame, left, mid, right);
        }
    }
    private static void merge(SortFrame frame, int left, int mid, int right) {
        int n1 = mid - left + 1;
        int n2 = right - mid;
        int[] leftArr = new int[n1];
        int[] rightArr = new int[n2];
        for (int i = 0; i < n1; ++i) {
            leftArr[i] = frame.arr[left + i];
        }
        for (int j = 0; j < n2; ++j) {
            rightArr[j] = frame.arr[mid + 1 + j];
        }
        int i = 0;
        int j = 0;
        int k = left;
        while (i < n1 && j < n2) {
            if (leftArr[i] <= rightArr[j]) {
                frame.arr[k] = leftArr[i];
                ++i;
            } else {
                frame.arr[k] = rightArr[j];
                ++j;
            }
            frame.updateView(k, -1);
            ++k;
        }
        while (i < n1) {
            frame.arr[k] = leftArr[i];
            frame.updateView(k, -1);
            ++i;
            ++k;
        }
        while (j < n2) {
            frame.arr[k] = rightArr[j];
            frame.updateView(k, -1);
            ++j;
            ++k;
        }
    }

    private static void startInsertionSort(SortFrame frame) {
        frame.recordStart();
        for (int i = 1; i < frame.arr.length; ++i) {
            int key = frame.arr[i];
            int j = i - 1;
            while (j >= 0 && frame.arr[j] > key) {
                frame.arr[j + 1] = frame.arr[j];
                frame.updateView(j, j + 1);
                --j;
            }
            frame.arr[j + 1] = key;
            frame.updateView(j + 1, i);
        }
        frame.recordEnd();
    }

    static class SortFrame extends JFrame {
        private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");
        final int[] arr;
        private final JPanel drawPanel;
        private final JLabel startLabel;
        private final JLabel endLabel;
        private final JLabel pureTimeLabel;
        private int idx1 = -1;
        private int idx2 = -1;
        private boolean done = false;
        private long startNano;
        private long delayNano = 0;

        public SortFrame(String title, int[] arr, int maxVal, int x, int y) {
            super(title);
            this.arr = arr;
            setSize(400, 450);
            setLocation(x, y);
            setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            setLayout(new BorderLayout());
            this.drawPanel = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    int colWidth = getWidth() / arr.length;
                    for (int i = 0; i < arr.length; ++i) {
                        int colHeight = (int) ((double) arr[i] / maxVal * (getHeight() - 10));
                        if (done) {
                            g.setColor(Color.GREEN);
                        } else if (i == idx1 || i == idx2) {
                            g.setColor(Color.RED);
                        } else {
                            g.setColor(Color.BLUE);
                        }
                        g.fillRect(i * colWidth, getHeight() - colHeight, colWidth - 1, colHeight);
                    }
                }
            };

            this.startLabel = new JLabel("Время начала: ");
            this.endLabel = new JLabel("Время окончания: ");
            this.pureTimeLabel = new JLabel("Чистое время работы: ");
            JPanel bottomPanel = new JPanel(new GridLayout(3, 1));
            bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            bottomPanel.add(this.startLabel);
            bottomPanel.add(this.endLabel);
            bottomPanel.add(this.pureTimeLabel);
            add(this.drawPanel, BorderLayout.CENTER);
            add(bottomPanel, BorderLayout.SOUTH);
            setVisible(true);
        }

        public void recordStart() {
            String startStr = LocalTime.now().format(TIME_FORMAT);
            this.startNano = System.nanoTime();
            SwingUtilities.invokeLater(() -> this.startLabel.setText("Время начала: " + startStr));
        }

        public void updateView(int i1, int i2) {
            this.idx1 = i1;
            this.idx2 = i2;
            this.drawPanel.repaint();
            long sleepStart = System.nanoTime();
            try {
                Thread.sleep(DELAY);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            this.delayNano += (System.nanoTime() - sleepStart);
        }

        public void recordEnd() {
            long endNano = System.nanoTime();
            String endStr = LocalTime.now().format(TIME_FORMAT);
            double pureMs = Math.max(0, endNano - this.startNano - this.delayNano) / 1_000_000.0;
            this.idx1 = -1;
            this.idx2 = -1;
            this.done = true;
            this.drawPanel.repaint();

            SwingUtilities.invokeLater(() -> {
                this.endLabel.setText("Время окончания: " + endStr);
                this.pureTimeLabel.setText(String.format("Время работы: %.3f мс", pureMs));
            });
        }
    }
}
