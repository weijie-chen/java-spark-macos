#!/usr/bin/env zsh

SPARK_VERSION="3.4.1"

# Ensure we are running in Zsh
if [ -z "${ZSH_VERSION:-}" ]; then
  exec zsh "$0" "$@"
fi

while [[ $# -gt 0 ]]; do
  case "$1" in
    --ver=*)
      SPARK_VERSION="${1#*=}"
      shift
      ;;
    --ver)
      shift
      SPARK_VERSION="$1"
      shift
      ;;
    *)
      shift
      ;;
  esac
done

if [[ -z "$SPARK_VERSION" ]]; then
  echo "Usage: $0 --ver x.y.z"
  exit 1
fi

curl -O "https://archive.apache.org/dist/spark/spark-${SPARK_VERSION}/spark-${SPARK_VERSION}-bin-hadoop3.tgz"
tar xvf "spark-${SPARK_VERSION}-bin-hadoop3.tgz"

INSTALL_DIR="/usr/local/spark-${SPARK_VERSION}"

if [ -e "$INSTALL_DIR" ]; then
  sudo rm -rf "$INSTALL_DIR"
fi

sudo mv "spark-${SPARK_VERSION}-bin-hadoop3" "$INSTALL_DIR"
sudo ln -sfn "$INSTALL_DIR" /usr/local/spark

# Point SPARK_HOME to the generic symlink
export SPARK_HOME="/usr/local/spark"
export PATH="$SPARK_HOME/bin:$PATH"
hash -r

if [ -f "$HOME/.zshrc" ]; then
  source "$HOME/.zshrc"
fi

spark-shell --version
