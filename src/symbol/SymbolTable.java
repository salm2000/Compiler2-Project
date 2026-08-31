package symbol;

import java.util.*;

/**
 * جدول الرموز - يدعم nested scopes
 */
public class SymbolTable {
    //symbol name
    //      ↓
    //list of symbols with that name

    //"x":string:key  → values(hash_map):[global x:symbol1, local x:symbol 2]
    // global x -> symbol
    // local x -> symbol
    private Map<String, List<Symbol>> symbols;  // اسم الرمز -> قائمة الرموز (للدعم scopes)
    private Stack<Integer> scopeStack;         // register last scope we arrive it
    private int currentScopeLevel;              // current Scope
    private int symbolCounter;                  // symbols num in hashmap

    public SymbolTable() {
        this.symbols = new HashMap<>();
        this.scopeStack = new Stack<>();
        this.currentScopeLevel = 0;
        this.symbolCounter = 0;
        enterScope(); // إنشاء الـ global scope
    }

    /**
     * إدخال scope جديد
     */
    public void enterScope() {
        currentScopeLevel++;
        scopeStack.push(currentScopeLevel);
    }

    /**
     * الخروج من scope الحالي
     */
    public void exitScope() {
        if (scopeStack.size() > 1) { // لا نخرج من global scope
            scopeStack.pop();
            currentScopeLevel = scopeStack.peek();
            // حذف الرموز في الـ scope الذي خرجنا منه
            removeSymbolsInScope(currentScopeLevel + 1);
        }
    }

    /**
     * الحصول على مستوى الـ scope الحالي
     */
    public int getCurrentScopeLevel() {
        return currentScopeLevel;
    }

    /**
     * إضافة رمز جديد إلى الجدول
     * @return true إذا تمت الإضافة بنجاح، false إذا كان الرمز موجوداً في نفس الـ scope
     */
    public boolean addSymbol(String name, SymbolType type, String dataType, int lineNumber) {
        return addSymbol(name, type, dataType, lineNumber, null);
    }

    /**
     * إضافة رمز جديد مع قيمة
     */
    public boolean addSymbol(String name, SymbolType type, String dataType, int lineNumber, Object value) {
        // التحقق من وجود الرمز في نفس الـ scope
        if (containsInCurrentScope(name)) {
            return false; // الرمز موجود بالفعل في هذا الـ scope
        }

        Symbol symbol = new Symbol(name, type, dataType, lineNumber, currentScopeLevel);
        if (value != null) {
            symbol.setValue(value);
        }
//“Get the list for this symbol name.
//If the list does not exist yet, create a new one automatically.
//Then add the symbol into the list.”
        symbols.computeIfAbsent(name, k -> new ArrayList<>()).add(symbol);
        symbolCounter++;
        return true;
    }

    /**
     * الحصول على رمز من الجدول (يبحث من الـ scope الحالي إلى الأعلى)
     */
    public Symbol getSymbol(String name) {
        List<Symbol> symbolList = symbols.get(name);
        if (symbolList == null || symbolList.isEmpty()) {
            return null;
        }

        // البحث من الـ scope الحالي إلى الأعلى
        for (int i = scopeStack.size() - 1; i >= 0; i--) {
            int scopeLevel = scopeStack.get(i);
            for (Symbol symbol : symbolList) {
                if (symbol.getScopeLevel() == scopeLevel) {
                    return symbol;
                }
            }
        }

        return null;
    }

    /**
     * الحصول على رمز من scope محدد
     */
    public Symbol getSymbol(String name, int scopeLevel) {
        List<Symbol> symbolList = symbols.get(name);
        if (symbolList == null) {
            return null;
        }

        for (Symbol symbol : symbolList) {
            if (symbol.getScopeLevel() == scopeLevel) {
                return symbol;
            }
        }

        return null;
    }

    /**
     * التحقق من وجود رمز في الـ scope الحالي
     */
    public boolean containsInCurrentScope(String name) {
        List<Symbol> symbolList = symbols.get(name);
        if (symbolList == null) {
            return false;
        }

        for (Symbol symbol : symbolList) {
            if (symbol.getScopeLevel() == currentScopeLevel) {
                return true;
            }
        }

        return false;
    }

    /**
     * التحقق من وجود رمز في أي scope
     */
    public boolean contains(String name) {
        return getSymbol(name) != null;
    }

    /**
     * حذف رمز من الـ scope الحالي
     */
    public boolean removeSymbol(String name) {
        List<Symbol> symbolList = symbols.get(name);
        if (symbolList == null) {
            return false;
        }

        boolean removed = symbolList.removeIf(symbol -> symbol.getScopeLevel() == currentScopeLevel);
        if (symbolList.isEmpty()) {
            symbols.remove(name);
        }

        if (removed) {
            symbolCounter--;
        }

        return removed;
    }

    /**
     * حذف جميع الرموز في scope محدد
     */
    private void removeSymbolsInScope(int scopeLevel) {
        List<String> keysToRemove = new ArrayList<>();
        int removedCount = 0;
        
        for (Map.Entry<String, List<Symbol>> entry : symbols.entrySet()) {
            List<Symbol> symbolList = entry.getValue();
            int beforeSize = symbolList.size();
            symbolList.removeIf(symbol -> symbol.getScopeLevel() == scopeLevel);
            int afterSize = symbolList.size();
            removedCount += (beforeSize - afterSize);
            
            if (symbolList.isEmpty()) {
                keysToRemove.add(entry.getKey());
            }
        }

        for (String key : keysToRemove) {
            symbols.remove(key);
        }
        
        // تحديث العداد
        symbolCounter -= removedCount;
    }

    /**
     * حذف جميع الرموز
     */
    public void clear() {
        symbols.clear();
        scopeStack.clear();
        currentScopeLevel = 0;
        symbolCounter = 0;
        enterScope(); // إعادة إنشاء global scope
    }

    /**
     * الحصول على جميع الرموز في الـ scope الحالي
     */
    public List<Symbol> getSymbolsInCurrentScope() {
        List<Symbol> result = new ArrayList<>();
        for (List<Symbol> symbolList : symbols.values()) {
            for (Symbol symbol : symbolList) {
                if (symbol.getScopeLevel() == currentScopeLevel) {
                    result.add(symbol);
                }
            }
        }
        return result;
    }

    /**
     * الحصول على جميع الرموز
     */
    public List<Symbol> getAllSymbols() {
        List<Symbol> result = new ArrayList<>();
        for (List<Symbol> symbolList : symbols.values()) {
            result.addAll(symbolList);
        }
        return result;
    }

    /**
     * الحصول على عدد الرموز
     */
    public int size() {
        return symbolCounter;
    }

    /**
     * التحقق من أن الجدول فارغ
     */
    public boolean isEmpty() {
        return symbols.isEmpty();
    }

    /**
     * طباعة جدول الرموز
     */
    public void print() {
        System.out.println("=== Symbol Table ===");
        System.out.println("Current Scope Level: " + currentScopeLevel);
        System.out.println("Total Symbols: " + size());
        System.out.println("Scope Stack: " + scopeStack);
        System.out.println();

        if (symbols.isEmpty()) {
            System.out.println("(Empty)");
            return;
        }

        // تجميع الرموز حسب الـ scope
        Map<Integer, List<Symbol>> symbolsByScope = new TreeMap<>();
        for (List<Symbol> symbolList : symbols.values()) {
            for (Symbol symbol : symbolList) {
                symbolsByScope.computeIfAbsent(symbol.getScopeLevel(), k -> new ArrayList<>()).add(symbol);
            }
        }

        // طباعة الرموز حسب الـ scope
        for (Map.Entry<Integer, List<Symbol>> entry : symbolsByScope.entrySet()) {
            int scopeLevel = entry.getKey();
            List<Symbol> scopeSymbols = entry.getValue();
            
            System.out.println("Scope Level " + scopeLevel + ":");
            for (Symbol symbol : scopeSymbols) {
                System.out.println("  " + symbol);
            }
            System.out.println();
        }
    }

    /**
     * طباعة جدول الرموز بشكل منسق
     */
    public void printFormatted() {
        System.out.println("================================================================");
        System.out.println("                      SYMBOL TABLE");
        System.out.println("================================================================");
        System.out.println("Current Scope Level: " + currentScopeLevel);
        System.out.println("Total Symbols: " + size());
        System.out.println("================================================================");

        if (symbols.isEmpty()) {
            System.out.println("(Empty)");
            System.out.println("================================================================");
            return;
        }

        // تجميع الرموز حسب الـ scope
        Map<Integer, List<Symbol>> symbolsByScope = new TreeMap<>();
        for (List<Symbol> symbolList : symbols.values()) {
            for (Symbol symbol : symbolList) {
                symbolsByScope.computeIfAbsent(symbol.getScopeLevel(), k -> new ArrayList<>()).add(symbol);
            }
        }

        // طباعة الرموز حسب الـ scope
        boolean first = true;
        for (Map.Entry<Integer, List<Symbol>> entry : symbolsByScope.entrySet()) {
            if (!first) {
                System.out.println("----------------------------------------------------------------");
            }
            first = false;

            int scopeLevel = entry.getKey();
            List<Symbol> scopeSymbols = entry.getValue();
            
            System.out.println("Scope Level " + scopeLevel + ":");
            System.out.println("----------------------------------------------------------------");
            
            for (Symbol symbol : scopeSymbols) {
                String line = String.format("  %-15s | %-10s | %-10s | Line: %-4d | Value: %s",
                        symbol.getName(),
                        symbol.getType(),
                        symbol.getDataType(),
                        symbol.getLineNumber(),
                        symbol.getValue() != null ? symbol.getValue() : "null");
                System.out.println(line);
            }
        }
        System.out.println("================================================================");
    }

    // ==================== توابع مساعدة إضافية للتحكم بالعمليات ====================

    /**
     * الحصول على جميع الرموز من نوع محدد
     * @param type نوع الرمز المطلوب
     * @return قائمة بالرموز من النوع المحدد
     */
    public List<Symbol> getSymbolsByType(SymbolType type) {
        List<Symbol> result = new ArrayList<>();
        for (List<Symbol> symbolList : symbols.values()) {
            for (Symbol symbol : symbolList) {
                if (symbol.getType() == type) {
                    result.add(symbol);
                }
            }
        }
        return result;
    }

    /**
     * الحصول على جميع الرموز من نوع بيانات محدد
     * @param dataType نوع البيانات المطلوب
     * @return قائمة بالرموز من نوع البيانات المحدد
     */
    public List<Symbol> getSymbolsByDataType(String dataType) {
        List<Symbol> result = new ArrayList<>();
        for (List<Symbol> symbolList : symbols.values()) {
            for (Symbol symbol : symbolList) {
                if (symbol.getDataType().equals(dataType)) {
                    result.add(symbol);
                }
            }
        }
        return result;
    }

    /**
     * الحصول على جميع الرموز في scope محدد
     * @param scopeLevel مستوى الـ scope
     * @return قائمة بالرموز في الـ scope المحدد
     */
    public List<Symbol> getSymbolsInScope(int scopeLevel) {
        List<Symbol> result = new ArrayList<>();
        for (List<Symbol> symbolList : symbols.values()) {
            for (Symbol symbol : symbolList) {
                if (symbol.getScopeLevel() == scopeLevel) {
                    result.add(symbol);
                }
            }
        }
        return result;
    }

    /**
     * الحصول على جميع أسماء الرموز
     * @return مجموعة بأسماء جميع الرموز
     */
    public Set<String> getAllSymbolNames() {
        return new HashSet<>(symbols.keySet());
    }

    /**
     * الحصول على عدد الرموز في scope محدد
     * @param scopeLevel مستوى الـ scope
     * @return عدد الرموز في الـ scope المحدد
     */
    public int getSymbolCountInScope(int scopeLevel) {
        return getSymbolsInScope(scopeLevel).size();
    }

    /**
     * الحصول على عدد الرموز من نوع محدد
     * @param type نوع الرمز
     * @return عدد الرموز من النوع المحدد
     */
    public int getSymbolCountByType(SymbolType type) {
        return getSymbolsByType(type).size();
    }

    /**
     * التحقق من وجود shadowing (رمز يخفي رمز آخر في scope أعلى)
     * @param name اسم الرمز
     * @return true إذا كان هناك shadowing
     */
    public boolean hasShadowing(String name) {
        List<Symbol> symbolList = symbols.get(name);
        if (symbolList == null || symbolList.size() <= 1) {
            return false;
        }
        // إذا كان هناك أكثر من رمز بنفس الاسم في scopes مختلفة، فهناك shadowing
        Set<Integer> scopeLevels = new HashSet<>();
        for (Symbol symbol : symbolList) {
            scopeLevels.add(symbol.getScopeLevel());
        }
        return scopeLevels.size() > 1;
    }

    /**
     * الحصول على جميع الرموز التي لديها shadowing
     * @return مجموعة بأسماء الرموز التي لديها shadowing
     */
    public Set<String> getShadowedSymbols() {
        Set<String> shadowed = new HashSet<>();
        for (String name : symbols.keySet()) {
            if (hasShadowing(name)) {
                shadowed.add(name);
            }
        }
        return shadowed;
    }

    /**
     * تحديث قيمة رمز موجود
     * @param name اسم الرمز
     * @param newValue القيمة الجديدة
     * @return true إذا تم التحديث بنجاح
     */
    public boolean updateSymbolValue(String name, Object newValue) {
        Symbol symbol = getSymbol(name);
        if (symbol != null) {
            symbol.setValue(newValue);
            return true;
        }
        return false;
    }

    /**
     * تحديث نوع بيانات رمز موجود
     * @param name اسم الرمز
     * @param newDataType نوع البيانات الجديد
     * @return true إذا تم التحديث بنجاح
     */
    public boolean updateSymbolDataType(String name, String newDataType) {
        Symbol symbol = getSymbol(name);
        if (symbol != null) {
            symbol.setDataType(newDataType);
            return true;
        }
        return false;
    }

    /**
     * الحصول على إحصائيات عن جدول الرموز
     * @return Map يحتوي على الإحصائيات
     */
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalSymbols", size());
        stats.put("currentScopeLevel", currentScopeLevel);
        stats.put("totalScopes", scopeStack.size());
        stats.put("isEmpty", isEmpty());
        
        // إحصائيات حسب النوع
        Map<SymbolType, Integer> typeCounts = new HashMap<>();
        for (SymbolType type : SymbolType.values()) {
            typeCounts.put(type, getSymbolCountByType(type));
        }
        stats.put("symbolsByType", typeCounts);
        
        // إحصائيات حسب الـ scope
        Map<Integer, Integer> scopeCounts = new HashMap<>();
        for (int i = 1; i <= currentScopeLevel; i++) {
            scopeCounts.put(i, getSymbolCountInScope(i));
        }
        stats.put("symbolsByScope", scopeCounts);
        
        stats.put("shadowedSymbolsCount", getShadowedSymbols().size());
        
        return stats;
    }

    /**
     * طباعة إحصائيات جدول الرموز
     */
    public void printStatistics() {
        Map<String, Object> stats = getStatistics();
        System.out.println("================================================================");
        System.out.println("                   SYMBOL TABLE STATISTICS");
        System.out.println("================================================================");
        System.out.println("Total Symbols: " + stats.get("totalSymbols"));
        System.out.println("Current Scope Level: " + stats.get("currentScopeLevel"));
        System.out.println("Total Scopes: " + stats.get("totalScopes"));
        System.out.println("Is Empty: " + stats.get("isEmpty"));
        System.out.println();
        
        System.out.println("Symbols by Type:");
        @SuppressWarnings("unchecked")
        Map<SymbolType, Integer> typeCounts = (Map<SymbolType, Integer>) stats.get("symbolsByType");
        for (Map.Entry<SymbolType, Integer> entry : typeCounts.entrySet()) {
            System.out.println("  " + entry.getKey() + ": " + entry.getValue());
        }
        System.out.println();
        
        System.out.println("Symbols by Scope:");
        @SuppressWarnings("unchecked")
        Map<Integer, Integer> scopeCounts = (Map<Integer, Integer>) stats.get("symbolsByScope");
        for (Map.Entry<Integer, Integer> entry : scopeCounts.entrySet()) {
            System.out.println("  Scope " + entry.getKey() + ": " + entry.getValue() + " symbols");
        }
        System.out.println();
        
        System.out.println("Shadowed Symbols: " + stats.get("shadowedSymbolsCount"));
        System.out.println("================================================================");
    }

    /**
     * التحقق من صحة جدول الرموز (validation)
     * @return قائمة بالأخطاء إن وجدت
     */
    public List<String> validate() {
        List<String> errors = new ArrayList<>();
        
        // التحقق من أن scopeStack غير فارغ
        if (scopeStack.isEmpty()) {
            errors.add("Scope stack is empty - should have at least global scope");
        }
        
        // التحقق من أن currentScopeLevel متسق مع scopeStack
        if (!scopeStack.isEmpty() && currentScopeLevel != scopeStack.peek()) {
            errors.add("Current scope level (" + currentScopeLevel + 
                      ") doesn't match top of stack (" + scopeStack.peek() + ")");
        }
        
        // التحقق من أن symbolCounter متسق مع العدد الفعلي
        int actualCount = getAllSymbols().size();
        if (symbolCounter != actualCount) {
            errors.add("Symbol counter (" + symbolCounter + 
                      ") doesn't match actual count (" + actualCount + ")");
        }
        
        // التحقق من أن جميع الرموز لها scope level صحيح
        for (Symbol symbol : getAllSymbols()) {
            if (symbol.getScopeLevel() < 1) {
                errors.add("Symbol '" + symbol.getName() + 
                          "' has invalid scope level: " + symbol.getScopeLevel());
            }
        }
        
        return errors;
    }

    /**
     * نسخ جدول الرموز الحالي (deep copy)
     * @return نسخة جديدة من جدول الرموز
     */
    public SymbolTable copy() {
        SymbolTable copy = new SymbolTable();
        
        // إعادة بناء الـ scopes
        while (copy.getCurrentScopeLevel() < currentScopeLevel) {
            copy.enterScope();
        }
        
        // نسخ جميع الرموز
        for (Symbol symbol : getAllSymbols()) {
            // الوصول إلى الـ scope الصحيح
            while (copy.getCurrentScopeLevel() > symbol.getScopeLevel()) {
                copy.exitScope();
            }
            while (copy.getCurrentScopeLevel() < symbol.getScopeLevel()) {
                copy.enterScope();
            }
            
            copy.addSymbol(symbol.getName(), symbol.getType(), 
                          symbol.getDataType(), symbol.getLineNumber(), 
                          symbol.getValue());
        }
        
        // إعادة الـ scope إلى المستوى الحالي
        while (copy.getCurrentScopeLevel() != currentScopeLevel) {
            if (copy.getCurrentScopeLevel() > currentScopeLevel) {
                copy.exitScope();
            } else {
                copy.enterScope();
            }
        }
        
        return copy;
    }

    /**
     * الحصول على جميع الرموز كـ Map منظمة حسب الـ scope
     * @return Map حيث المفتاح هو scope level والقيمة هي قائمة الرموز
     */
    public Map<Integer, List<Symbol>> getSymbolsByScopeMap() {
        Map<Integer, List<Symbol>> result = new TreeMap<>();
        for (Symbol symbol : getAllSymbols()) {
            result.computeIfAbsent(symbol.getScopeLevel(), k -> new ArrayList<>()).add(symbol);
        }
        return result;
    }

    /**
     * البحث عن رموز تحتوي على نص معين في الاسم
     * @param pattern النص المطلوب البحث عنه
     * @return قائمة بالرموز التي تحتوي على النص في الاسم
     */
    public List<Symbol> searchSymbolsByName(String pattern) {
        List<Symbol> result = new ArrayList<>();
        String lowerPattern = pattern.toLowerCase();
        for (Symbol symbol : getAllSymbols()) {
            if (symbol.getName().toLowerCase().contains(lowerPattern)) {
                result.add(symbol);
            }
        }
        return result;
    }

    /**
     * الحصول على عمق الـ scope الحالي (عدد الـ scopes المتداخلة)
     * @return عمق الـ scope
     */
    public int getScopeDepth() {
        return scopeStack.size();
    }

    /**
     * التحقق من أن الـ scope الحالي هو global scope
     * @return true إذا كان الـ scope الحالي هو global scope
     */
    public boolean isGlobalScope() {
        return currentScopeLevel == 1 && scopeStack.size() == 1;
    }
}

