import java.util.ArrayList;
import java.util.Scanner;

// the NFA structure
class NFA {
    int numStates;
    char[] alphabet;
    int[][][] transitions;
    int startState;
    boolean[] acceptStates;
    int epsilonIndex = -1;

    // NFA initialization
    public NFA(int numStates, char[] alphabet) {
        this.numStates = numStates;
        this.alphabet = alphabet;
        this.transitions = new int[numStates][alphabet.length][];
        this.acceptStates = new boolean[numStates];

        // Look for ε in alphabet
        for (int i = 0; i < alphabet.length; i++) {
            if (alphabet[i] == 'e') {
                epsilonIndex = i;//خزن مكانوا فى الindex
                break;
            }
        }
    }

    public void setTransitions(int state, int symbolIndex, int[] nextStates) {
        transitions[state][symbolIndex] = nextStates;
    }

    public int[] epsilonClosure(int[] states) { //ال ε بس يودينى فين
        boolean[] visited = new boolean[numStates];//عشان مروحش للحاجة مرتين
        ArrayList<Integer> closure = new ArrayList<>();//كل الحالات اللى ε توصلنا ليها
        ArrayList<Integer> stack = new ArrayList<>();

        for (int s : states) {
            visited[s] = true;//تجنب ال انفنتى لوب
            closure.add(s);//تخزين جميع الحالات بعدها نضيف الحالات اللى فيها ε
            stack.add(s);//تخزين جميع الحالات
        }

        while (!stack.isEmpty()) {//عشان اسرش على الε
            int curr = stack.remove(0);//شيل  الحالة الاولى من الاستاك
            if (epsilonIndex == -1) continue;//لو مفيش ε متضيعش وقت

            int[] next = transitions[curr][epsilonIndex];//الحالات اللى ε بيروحلها فقط
            if (next != null) {//لو فى انتقال مش فاضية
                for (int n : next) {
                    if (!visited[n]) {//لو مدخلتهاش قبل كدا
                        visited[n] = true;
                        closure.add(n);
                    }
                }
            }
        }
        int[] result = new int[closure.size()];
        for (int i = 0; i < closure.size(); i++) result[i] = closure.get(i);
        return result;
    }

    public void printNFA() {
        System.out.println("\n NFA : ");
        for (int state = 0; state < numStates; state++) {
            for (int i = 0; i < alphabet.length; i++) {
                int[] targets = transitions[state][i];
                if (targets != null) {
                    System.out.print("From state q" + state + " on '" + alphabet[i] + "' → ");
                    for (int t : targets) System.out.print("q" + t + " ");
                    System.out.println();
                }
            }
        }
        System.out.println("Start State: q" + startState);
        System.out.print("Accept States: ");
        for (int i = 0; i < numStates; i++) {
            if (acceptStates[i]) System.out.print("q" + i + " ");
        }
        System.out.println("\n----------------------");
    }
}

// Converts NFA ➜ DFA
class NFAtoDFAConverter {
    NFA nfa;
    ArrayList<int[]> dfaStates = new ArrayList<>();
    ArrayList<int[]> dfaTransitions = new ArrayList<>();
    ArrayList<Integer> dfaAcceptStates = new ArrayList<>();

    public NFAtoDFAConverter(NFA nfa) {
        this.nfa = nfa;
    }

    private boolean areEqual(int[] a, int[] b) {//يمنع التكرار فى  dfa
        if (a.length != b.length) return false;
        for (int val : a) {
            boolean found = false;
            for (int val2 : b) {
                if (val == val2) {
                    found = true;
                    break;
                }
            }
            if (!found) return false;
        }
        return true;
    }

    private int getDFAStateIndex(int[] state) {
        for (int i = 0; i < dfaStates.size(); i++) {
            if (areEqual(dfaStates.get(i), state)) return i;
        }
        return -1;
    }

    private int[] move(int[] states, int symbolIndex) {
        ArrayList<Integer> result = new ArrayList<>();
        for (int s : states) {
            int[] next = nfa.transitions[s][symbolIndex];
            if (next != null) {
                for (int x : next) {
                    if (!result.contains(x)) result.add(x);
                }
            }
        }
        int[] arr = new int[result.size()];
        for (int i = 0; i < result.size(); i++) arr[i] = result.get(i);
        return arr;
    }

    private boolean containsAcceptState(int[] state) {
        for (int s : state) {
            if (nfa.acceptStates[s]) return true;
        }
        return false;
    }

    public void convert() {
        ArrayList<int[]> unmarked = new ArrayList<>();
        int[] start = nfa.epsilonClosure(new int[]{nfa.startState});
        dfaStates.add(start);
        unmarked.add(start);

        while (!unmarked.isEmpty()) {
            int[] current = unmarked.remove(0);
            int[] transitions = new int[nfa.alphabet.length];

            for (int i = 0; i < nfa.alphabet.length; i++) {
                if (nfa.alphabet[i] == 'e') {
                    transitions[i] = -1;
                    continue;
                }

                int[] moved = move(current, i);
                int[] closure = nfa.epsilonClosure(moved);

                if (closure.length == 0) {
                    transitions[i] = -1;
                    continue;
                }

                int index = getDFAStateIndex(closure);
                if (index == -1) {
                    dfaStates.add(closure);
                    unmarked.add(closure);
                    index = dfaStates.size() - 1;
                }

                transitions[i] = index;
            }

            dfaTransitions.add(transitions);

            if (containsAcceptState(current)) {
                dfaAcceptStates.add(dfaStates.size() - 1);
            }
        }
    }

    public void printDFA() {
        System.out.println("\nDFA Output :");
        for (int i = 0; i < dfaStates.size(); i++) {
            System.out.print("DFA State q" + i + " (NFA: q");
            for (int s : dfaStates.get(i)) System.out.print(s + " ");
            System.out.print(")");
            if (dfaAcceptStates.contains(i)) System.out.print(" [Accept]");
            System.out.println();

            int[] transitions = dfaTransitions.get(i);
            for (int j = 0; j < transitions.length; j++) {
                if (nfa.alphabet[j] == 'e') continue;
                System.out.println("  on '" + nfa.alphabet[j] + "' → " + (transitions[j] == -1 ? "∅" : "DFA State q" + transitions[j]));
            }
        }
    }


}

// Main driver class
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("Choose NFA Example:\n1 \n2");
        int choice = sc.nextInt();

        NFA nfa;
        if (choice == 1) {
            char[] alphabet = {'a', 'b'};
            nfa = new NFA(2, alphabet);
            nfa.setTransitions(0, 0, new int[]{0});
            nfa.setTransitions(0, 1, new int[]{1});
            nfa.setTransitions(1, 0, new int[]{0});
            nfa.setTransitions(1, 1, new int[]{0});
            nfa.startState = 0;
            nfa.acceptStates[0] = true;
        } else {
            char[] alphabet = {'a', 'b', 'e'};
            nfa = new NFA(3, alphabet);
            nfa.setTransitions(0, 2, new int[]{1}); // ε
            nfa.setTransitions(1, 0, new int[]{0, 2}); // a
            nfa.setTransitions(1, 1, new int[]{2}); // b
            nfa.setTransitions(0, 0, new int[]{2}); // a
            nfa.setTransitions(2, 1, new int[]{2}); // b
            nfa.startState = 0;
            nfa.acceptStates[1] = true;
        }

        // Show NFA
        nfa.printNFA();

        // Convert & print DFA
        NFAtoDFAConverter converter = new NFAtoDFAConverter(nfa);
        converter.convert();
        converter.printDFA();

    }
}