BACKEND_DIR := backend
FRONTEND_DIR := frontend

.PHONY: backend frontend install install-backend install-frontend test

backend:
	cd $(BACKEND_DIR) && mvn spring-boot:run

frontend:
	cd $(FRONTEND_DIR) && npm run dev

install-backend:
	cd $(BACKEND_DIR) && mvn install -DskipTests

install-frontend:
	cd $(FRONTEND_DIR) && npm install

install: install-backend install-frontend

test:
	cd $(BACKEND_DIR) && mvn test
