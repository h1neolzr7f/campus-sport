.PHONY: verify api-docs docker-up docker-down

verify:
	python3 scripts/verify_stack.py

api-docs:
	python3 scripts/verify_stack.py --write-api-doc docs/API_ENDPOINTS.md

docker-up:
	docker compose up --build -d

docker-down:
	docker compose down -v
