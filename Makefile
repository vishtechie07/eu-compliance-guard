.PHONY: build test verify clean run docker-build docker-run help

MVN := ./mvnw
JAR := target/eu-compliance-guard-1.0.0.jar

help: ## Show this help message
	@grep -E '^[a-zA-Z_-]+:.*?## .*$$' $(MAKEFILE_LIST) | \
		awk 'BEGIN {FS = ":.*?## "}; {printf "  \033[36m%-18s\033[0m %s\n", $$1, $$2}'

build: ## Build the fat JAR (skip tests)
	$(MVN) --no-transfer-progress clean package -DskipTests

test: ## Run all unit tests
	$(MVN) --no-transfer-progress test

verify: ## Run tests + generate JaCoCo HTML coverage report
	$(MVN) --no-transfer-progress clean verify
	@echo "Coverage report: target/site/jacoco/index.html"

security: ## Run OWASP dependency vulnerability scan
	$(MVN) --no-transfer-progress dependency-check:check
	@echo "OWASP report: target/dependency-check-report.html"

clean: ## Remove build artifacts
	$(MVN) --no-transfer-progress clean

run: build ## Build and run the MCP server locally (blocks on STDIN)
	java -jar $(JAR)

docker-build: ## Build the Docker image
	docker build -t eu-compliance-guard:1.0.0 .

docker-run: docker-build ## Run the server in Docker (interactive STDIO)
	docker run --rm -i eu-compliance-guard:1.0.0
