# Encontra todas as pastas que começam por US (ex: US101, US102)
SUBDIRS := $(wildcard us*)

# Regra 'phony' para evitar confusão com ficheiros reais
.PHONY: all run clean $(SUBDIRS)

# Ao fazer 'make run', ele corre a regra para cada subdiretoria
run: $(SUBDIRS)

# A regra para cada subdiretoria
$(SUBDIRS):
	@echo "--------------------------------------"
	@echo "A correr testes em $@"
	@$(MAKE) -C $@ run
	@echo "--------------------------------------"

# Se quiseres limpar tudo de uma vez
clean:
	for dir in $(SUBDIRS); do \
		$(MAKE) -C $$dir clean; \
	done