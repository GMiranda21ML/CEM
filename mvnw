#!/usr/bin/env bash
# Wrapper LOCAL (não é o Maven Wrapper oficial) para compilar/rodar o cem com o JDK
# que o projeto exige (D5 pede Java 25+; o plugin nullability pede 21+).
# Não altera o JAVA_HOME/java padrão do sistema (que permanece 17 para tudo o resto).
export JAVA_HOME="/usr/lib/jvm/java-26-openjdk"
export PATH="$JAVA_HOME/bin:$PATH"
exec mvn "$@"
