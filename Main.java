import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

class Account {
    private int balance;
    private final ReentrantLock lock = new ReentrantLock();
    private final Condition enoughMoney = lock.newCondition();

    public void deposit(int amount) {
        lock.lock();
        try {
            balance += amount;
            System.out.println("Пополнено на: " + amount + ", текущий баланс: " + balance);
            enoughMoney.signalAll(); // уведомляем ожидающие потоки
        } finally {
            lock.unlock();
        }
    }
   public void withdraw(int amount) throws InterruptedException {
        lock.lock();
        try {
            while (balance < amount) {
                System.out.println("Ожидание достаточного баланса для снятия " + amount + ". Текущий баланс: " + balance);
                enoughMoney.await(); // ждем, пока баланс станет достаточным
            }
            balance -= amount;
            System.out.println("Снято: " + amount + ", баланс после снятия: " + balance);
        } finally {
            lock.unlock();
        }
    }
    int getBalance() {
        lock.lock();
        try {
            return balance;
        } finally {
            lock.unlock();
        }
    }
}
class DepositThread extends Thread {
    private final Account account;

    DepositThread(Account account) {
        this.account = account;
    }
    public void run() {
        while (!isInterrupted()) {
            int amount = ThreadLocalRandom.current().nextInt(100, 501); // случайная сумма от 100 до 500
            account.deposit(amount);
            try {
                Thread.sleep(300); //задержка между пополнениями
            } catch (InterruptedException e) {
                interrupt();
            }
        }
    }
}
public class Main {
    public static void main(String[] args) throws InterruptedException {

        Account account = new Account();
        DepositThread depositThread = new DepositThread(account);
        depositThread.start();
        int withdrawAmount = 3333; // сумма, которую нужно снять
        System.out.println("Попытка снять " + withdrawAmount + " после накопления достаточной суммы...");
        account.withdraw(withdrawAmount);
        System.out.println("Остаток на счете: " + account.getBalance());
        depositThread.interrupt(); // останавливаем поток пополнения
    }
}