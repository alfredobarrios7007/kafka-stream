# Start all services
docker-compose up -d

# Start only Kafka and ZooKeeper
docker-compose up -d zookeeper kafka

# View logs
docker-compose logs -f kafka
docker-compose logs -f zookeeper

# Stop all services
docker-compose down

# Stop and remove volumes
docker-compose down -v

# Execute commands inside Kafka container
docker-compose exec kafka kafka-topics --bootstrap-server localhost:9092 --list
docker-compose exec kafka kafka-console-producer --bootstrap-server localhost:9092 --topic test-topic
docker-compose exec kafka kafka-console-consumer --bootstrap-server localhost:9092 --topic test-topic --from-beginning

# Create a topic
docker-compose exec kafka kafka-topics --create --topic quickstart-events --bootstrap-server localhost:9092

# Produce messages
docker-compose exec kafka bash -c "seq 100 | kafka-console-producer --topic quickstart-events --bootstrap-server localhost:9092"

# Consume messages
docker-compose exec kafka kafka-console-consumer --topic quickstart-events --from-beginning --bootstrap-server localhost:9092