# DT071

Đề tài **DT071: Bảo vệ bí mật và thông tin nhạy cảm trong log ứng dụng** — Tái lập thí nghiệm **SDLog** (Aghili et al., *ACM TOSEM* 2026, DOI: `10.1145/3833386`) và phát triển mở rộng cho bài toán bảo vệ bí mật ứng dụng cuối kỳ.

## Cấu trúc chính

- [sdlog_rq2_android/](sdlog_rq2_android/README.md): Tái lập trung thực thí nghiệm **SDLog RQ2** trên tập `Android_2k` (`microsoft/codebert-base`, LOOCV), kèm baseline 8 regex từ Bảng 4 (`500` hoán vị) và 3 bảng đối chiếu với Bảng 5 bài báo.
- [sdlog_final_dt071/](sdlog_final_dt071/README.md): Phần phát triển & mở rộng cuối kỳ gồm:
  - **Modified SDLog** (`CodeBERT + Residual BiLSTM + Class-Weighted Focal Loss`) trong [modified_model.py](sdlog_final_dt071/modified_model.py).
  - **Multi-dataset Benchmark** trên 4 miền LogHub (`Android`, `Mac`, `Spark`, `OpenSSH`) cho cả RQ2 (0-shot unseen) và RQ3 (`20 / 50 / 100-shot` fine-tuning).
  - **DT071 Application Secrets & Structured JSON Redaction Pipeline** (`B-SECRET`: API key, JWT/Bearer, AWS key, DB password) trong [dt071_generate_app_logs.py](sdlog_final_dt071/dt071_generate_app_logs.py) và [dt071_secret_experiment.py](sdlog_final_dt071/dt071_secret_experiment.py).
  - Bảng tổng hợp đầy đủ tại [final_comparison_report.md](sdlog_final_dt071/final_comparison_report.md) và [final_benchmark_summary.csv](sdlog_final_dt071/final_benchmark_summary.csv).

- [docs/index.html](docs/index.html): Trang web trình bày kết quả, tải về và mở bằng trình duyệt là xem được, không cần cài đặt.
- [docs/report_images/](docs/report_images/): Các hình dùng trong báo cáo Word (`hinh_01` đến `hinh_12` ứng với Hình 1 đến Hình 12).
- [requirements.txt](requirements.txt): Danh sách thư viện Python.

## Cài đặt

Môi trường đã dùng: Windows 11, Python 3.13, GPU NVIDIA RTX 3050 Laptop (CUDA 12.6). Chạy các lệnh sau trong PowerShell:

```powershell
# 1. Tải mã nguồn
git clone https://github.com/ThuKhuong/LAB_AT_BMHTTT.git
cd LAB_AT_BMHTTT\DT071

# 2. Tải SDLog gốc (dữ liệu LogHub đã gán nhãn và hàm chấm điểm của bài báo)
git clone https://github.com/mooselab/SDLog.git
git -C SDLog checkout 11ded5ab3794bf9970cae4e71f0f1fedce7c1d2e

# 3. Tạo môi trường và cài thư viện
python -m venv .venv_sdlog
.\.venv_sdlog\Scripts\python.exe -m pip install -r requirements.txt
```

## Chạy chương trình

Chạy từ thư mục `DT071`, theo đúng thứ tự vì bước 4 cần mô hình tạo ra ở bước 1:

```powershell
$PY = ".\.venv_sdlog\Scripts\python.exe"

# 1. Huấn luyện Modified SDLog trên Android
& $PY -u .\sdlog_final_dt071\run_multidataset_benchmark.py --target Android --model-type modified --run-rq3

# 2. Chạy ba tập còn lại (Mac, Spark, OpenSSH)
& $PY -u .\sdlog_final_dt071\run_all_targets.py

# 3. Sinh log ứng dụng JSON có bí mật giả
& $PY .\sdlog_final_dt071\dt071_generate_app_logs.py

# 4. Huấn luyện thêm nhãn B-SECRET, đánh giá và che log
& $PY -u .\sdlog_final_dt071\dt071_secret_experiment.py
```

Phần tái lập SDLog gốc trên Android có hướng dẫn riêng tại [sdlog_rq2_android/README.md](sdlog_rq2_android/README.md).

## Lưu ý về dữ liệu bí mật

Repository không chứa mật khẩu, API key hay token thật. Mọi khóa, token và tên người dùng trong log ứng dụng đều là dữ liệu giả, do [dt071_generate_app_logs.py](sdlog_final_dt071/dt071_generate_app_logs.py) sinh ngẫu nhiên để thử nghiệm. Tệp [redacted_test_logs.jsonl](sdlog_final_dt071/dt071_results/redacted_test_logs.jsonl) là kết quả gốc của mô hình và còn 2 khóa giả dạng `client_secret=cs_...` chưa được che. Đây là 2 trường hợp mô hình bỏ sót, được giữ nguyên để đối chiếu với phần phân tích lỗi.

## Tóm tắt kết quả nổi bật

- **Tái lập SDLog RQ2 trên Android**: `P 91.79% | R 73.93% | F1 81.90%` (tác giả Bảng 5: `80.5% / 89.9% / 84.9%`; Regex baseline trên Android: `F1 41.16% – 42.45%`).
- **Modified SDLog (TB Macro 4 tập LogHub RQ2)**: `P 81.81% | R 66.63% | F1 70.24%` (tăng **`+10.02` điểm % F1** và **`+11.30` điểm % Recall** so với Baseline chạy cùng máy `60.22%`).
- **DT071 JSON App Logs (`700` log có secret & từ khóa nhiễu)**: `P 98.18% | R 98.34% | F1 98.26%`, **Secret Recall `99.79%`**, **False Redaction Rate `0.9005%`**, độ trễ **`15.921 ms/log`**.

> Ghi chú: Trọng số mô hình (`*.safetensors`, `checkpoints/`) và môi trường `.venv_sdlog/` được loại trừ qua `.gitignore` theo giới hạn dung lượng GitHub; xem hướng dẫn chạy lại trong `sdlog_rq2_android/README.md` và `sdlog_final_dt071/README.md`.
