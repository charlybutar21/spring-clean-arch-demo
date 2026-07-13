import os
import shutil
import re

base_dir = "src/main/java/com/bank/transfer"
test_dir = "src/test/java/com/bank/transfer"

def replace_in_file(filepath, replacements):
    with open(filepath, 'r') as f:
        content = f.read()
    for old, new in replacements.items():
        content = content.replace(old, new)
    with open(filepath, 'w') as f:
        f.write(content)

def move_file(src, dst):
    if not os.path.exists(src):
        return
    os.makedirs(os.path.dirname(dst), exist_ok=True)
    shutil.move(src, dst)

moves = [
    # Domain -> Entities
    (f"{base_dir}/domain/entity/Account.java", f"{base_dir}/entities/Account.java"),
    (f"{base_dir}/domain/entity/Transaction.java", f"{base_dir}/entities/Transaction.java"),
    (f"{base_dir}/domain/exception/InsufficientBalanceException.java", f"{base_dir}/entities/exception/InsufficientBalanceException.java"),
    (f"{base_dir}/domain/exception/AccountNotFoundException.java", f"{base_dir}/entities/exception/AccountNotFoundException.java"),

    # Application -> Usecases
    (f"{base_dir}/application/port/in/TransferMoneyUseCase.java", f"{base_dir}/usecases/TransferMoneyInputBoundary.java"),
    (f"{base_dir}/application/usecase/TransferMoneyCommand.java", f"{base_dir}/usecases/TransferMoneyRequestModel.java"),
    (f"{base_dir}/application/port/out/AccountRepositoryPort.java", f"{base_dir}/usecases/AccountGateway.java"),
    (f"{base_dir}/application/port/out/TransactionRepositoryPort.java", f"{base_dir}/usecases/TransactionGateway.java"),
    (f"{base_dir}/application/service/TransferMoneyService.java", f"{base_dir}/usecases/TransferMoneyInteractor.java"),
    
    # Presentation -> Adapters (Controllers)
    (f"{base_dir}/presentation/controller/AccountController.java", f"{base_dir}/adapters/controller/AccountController.java"),
    (f"{base_dir}/presentation/dto/TransferRequestDto.java", f"{base_dir}/adapters/controller/dto/TransferRequestDto.java"),
    (f"{base_dir}/presentation/dto/TransferResponseDto.java", f"{base_dir}/adapters/controller/dto/TransferResponseDto.java"),
    
    # Infrastructure -> Adapters (Gateways / Mappers)
    (f"{base_dir}/infrastructure/persistence/adapter/AccountRepositoryAdapter.java", f"{base_dir}/adapters/gateway/AccountDatabaseGatewayImpl.java"),
    (f"{base_dir}/infrastructure/persistence/adapter/TransactionRepositoryAdapter.java", f"{base_dir}/adapters/gateway/TransactionDatabaseGatewayImpl.java"),
    (f"{base_dir}/infrastructure/persistence/mapper/AccountMapper.java", f"{base_dir}/adapters/gateway/mapper/AccountMapper.java"),
    (f"{base_dir}/infrastructure/persistence/mapper/TransactionMapper.java", f"{base_dir}/adapters/gateway/mapper/TransactionMapper.java"),
    
    # Infrastructure -> Frameworks (DB)
    (f"{base_dir}/infrastructure/persistence/entity/AccountJpaEntity.java", f"{base_dir}/frameworks/db/AccountJpaEntity.java"),
    (f"{base_dir}/infrastructure/persistence/entity/TransactionJpaEntity.java", f"{base_dir}/frameworks/db/TransactionJpaEntity.java"),
    (f"{base_dir}/infrastructure/persistence/repository/AccountJpaRepository.java", f"{base_dir}/frameworks/db/AccountJpaRepository.java"),
    (f"{base_dir}/infrastructure/persistence/repository/TransactionJpaRepository.java", f"{base_dir}/frameworks/db/TransactionJpaRepository.java"),
    
    # Infrastructure -> Frameworks (AOP)
    (f"{base_dir}/infrastructure/aop/LoggingAspect.java", f"{base_dir}/frameworks/aop/LoggingAspect.java"),
    
    # Presentation -> Frameworks (Web)
    (f"{base_dir}/presentation/exception/GlobalExceptionHandler.java", f"{base_dir}/frameworks/web/GlobalExceptionHandler.java"),
    (f"{base_dir}/presentation/exception/ErrorResponse.java", f"{base_dir}/frameworks/web/ErrorResponse.java"),

    # Test moves
    (f"{test_dir}/domain/entity/AccountTest.java", f"{test_dir}/entities/AccountTest.java"),
    (f"{test_dir}/application/service/TransferMoneyServiceTest.java", f"{test_dir}/usecases/TransferMoneyInteractorTest.java"),
]

for src, dst in moves:
    move_file(src, dst)

# Replacements
replacements = {
    # Packages
    "com.bank.transfer.domain.entity": "com.bank.transfer.entities",
    "com.bank.transfer.domain.exception": "com.bank.transfer.entities.exception",
    "com.bank.transfer.application.port.in": "com.bank.transfer.usecases",
    "com.bank.transfer.application.port.out": "com.bank.transfer.usecases",
    "com.bank.transfer.application.usecase": "com.bank.transfer.usecases",
    "com.bank.transfer.application.service": "com.bank.transfer.usecases",
    
    "com.bank.transfer.presentation.controller": "com.bank.transfer.adapters.controller",
    "com.bank.transfer.presentation.dto": "com.bank.transfer.adapters.controller.dto",
    
    "com.bank.transfer.infrastructure.persistence.adapter": "com.bank.transfer.adapters.gateway",
    "com.bank.transfer.infrastructure.persistence.mapper": "com.bank.transfer.adapters.gateway.mapper",
    
    "com.bank.transfer.infrastructure.persistence.entity": "com.bank.transfer.frameworks.db",
    "com.bank.transfer.infrastructure.persistence.repository": "com.bank.transfer.frameworks.db",
    "com.bank.transfer.infrastructure.aop": "com.bank.transfer.frameworks.aop",
    "com.bank.transfer.presentation.exception": "com.bank.transfer.frameworks.web",
    
    # Class renames
    "TransferMoneyUseCase": "TransferMoneyInputBoundary",
    "TransferMoneyCommand": "TransferMoneyRequestModel",
    "AccountRepositoryPort": "AccountGateway",
    "TransactionRepositoryPort": "TransactionGateway",
    "TransferMoneyService": "TransferMoneyInteractor",
    "AccountRepositoryAdapter": "AccountDatabaseGatewayImpl",
    "TransactionRepositoryAdapter": "TransactionDatabaseGatewayImpl",
}

def apply_replacements(directory):
    for root, _, files in os.walk(directory):
        for file in files:
            if file.endswith(".java"):
                replace_in_file(os.path.join(root, file), replacements)

apply_replacements("src")

# Clean up empty directories
for root, dirs, files in os.walk(base_dir, topdown=False):
    if not os.listdir(root):
        os.rmdir(root)
for root, dirs, files in os.walk(test_dir, topdown=False):
    if not os.listdir(root):
        os.rmdir(root)

print("Refactoring complete.")
