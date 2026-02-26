#include <stdio.h>
#include "asm.h"

#define BUFFER_SIZE 5

int main() {
    // 1. Inicialização das variáveis de controlo
    int buffer[BUFFER_SIZE] = {0}; // Inicializa tudo a 0 para ser mais fácil ler
    int length = BUFFER_SIZE;
    int nelem = 0;
    int tail = 0;
    int head = 0;
    int res = 0;

    printf("=== Teste do Circular Buffer (Tamanho: %d) ===\n", length);

    // 2. Loop de Teste
    // Vamos inserir 7 valores. Como o tamanho é 5:
    // - Os primeiros 5 devem encher o buffer.
    // - Os últimos 2 devem testar a lógica circular (overwrite).
    for (int i = 1; i <= 7; i++) {
        int value_to_insert = i * 10; // Valores: 10, 20, 30...

        printf("\n--- Inserindo valor: %d ---\n", value_to_insert);

        // Chamada à função Assembly
        // Importante: Passamos os endereços (&) de nelem, tail e head
        res = enqueue_value(buffer, length, &nelem, &tail, &head, value_to_insert);

        // 3. Mostrar estado atual
        printf("  Resultado (1=Cheio): %d\n", res);
        printf("  Estado: nelem=%d, head=%d, tail=%d\n", nelem, head, tail);
        
        printf("  Buffer: [ ");
        for (int j = 0; j < length; j++) {
            printf("%d ", buffer[j]);
        }
        printf("]\n");
    }

    return 0;
}