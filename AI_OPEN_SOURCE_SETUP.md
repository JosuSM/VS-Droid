# Open-Source AI Setup for VS Droid

This guide configures VS Droid with the recommended open-source coding models from Gemini.

## Recommended models

- Qwen 2.5 Coder: `qwen2.5-coder:7b`
- DeepSeek Coder: `deepseek-coder:6.7b`
- DeepSeek R1 (small): `deepseek-r1:1.5b`

## Option A: Ollama (easiest local setup)

1. Install Ollama on your computer.
2. Pull at least one model:

```bash
ollama pull qwen2.5-coder:7b
ollama pull deepseek-coder:6.7b
ollama pull deepseek-r1:1.5b
```

3. Start Ollama API (default port 11434):

```bash
ollama serve
```

4. In VS Droid Settings -> AI Assistant:
- API Base URL: `http://<YOUR_PC_LAN_IP>:11434/v1`
- Model: choose one preset chip or type model name
- API Key: leave empty for Ollama

## Option B: vLLM (faster server inference)

Use vLLM with an OpenAI-compatible endpoint and point VS Droid to it:

- API Base URL: `http://<SERVER_IP>:<PORT>/v1`
- Model: deployed model name in vLLM

## Notes

- If VS Droid and your model server are on different devices, both must be on the same network.
- For offline-only mode on phone, keep using `local://on-device` and optional on-device assistant.
- For stronger coding quality, use Qwen/DeepSeek with Ollama or vLLM.
