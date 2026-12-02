.PHONY: verify test-security api-docs docker-up docker-down

verify: test-security
	python3 scripts/verify_stack.py

test-security:
	mkdir -p /tmp/campus-sport-sec-test
	javac -encoding UTF-8 -d /tmp/campus-sport-sec-test \
		admin/src/main/java/com/example/project/common/FileUploadSecurity.java \
		admin/src/test/java/com/example/project/common/FileUploadSecurityTest.java
	java -cp /tmp/campus-sport-sec-test com.example.project.common.FileUploadSecurityTest
	rm -rf /tmp/campus-sport-sec-test

api-docs:
	python3 scripts/verify_stack.py --write-api-doc docs/API_ENDPOINTS.md

docker-up:
	docker compose up --build -d

docker-down:
	docker compose down -v
