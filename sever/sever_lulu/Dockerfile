FROM python:3.10-slim

RUN apt-get update && apt-get install -y \
    wget \
    bzip2 \
    libsndfile1 \
    ffmpeg \
    && rm -rf /var/lib/apt/lists/*

RUN wget -q https://github.com/rhasspy/piper/releases/download/2023.11.14-2/piper_linux_x86_64.tar.gz \
    && tar -xzf piper_linux_x86_64.tar.gz \
    && mv piper /usr/local/bin/piper \
    && rm piper_linux_x86_64.tar.gz

WORKDIR /app
COPY . .

RUN pip install --no-cache-dir -r requirements.txt

RUN mkdir -p /app/models && \
    wget -q https://github.com/k2-fsa/sherpa-onnx/releases/download/asr-models/sherpa-onnx-zipformer-vi-30M-2026-02-09.tar.bz2 \
        -O /tmp/sherpa_vi.tar.bz2 && \
    tar -xjf /tmp/sherpa_vi.tar.bz2 -C /app/models && \
    rm /tmp/sherpa_vi.tar.bz2

EXPOSE 7860

CMD ["uvicorn", "main:app", "--host", "0.0.0.0", "--port", "7860"]