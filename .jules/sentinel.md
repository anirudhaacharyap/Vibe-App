## 2025-05-13 - [Hardcoded Database Password]
**Vulnerability:** DB_PASSWORD was hardcoded in ml-service/kafka/music_consumer.py.
**Learning:** The ml-service reads configuration directly in python instead of using env vars.
**Prevention:** Load db config using `os.getenv('DB_PASSWORD')` instead.
