import { computed, type ComputedRef } from 'vue';
import common from "@/utils/common";

export const createNestedManager = () => {
    const computedCache = new Map<string, ComputedRef>();

    const useNestedModel = (modelValue: any, path: string) => {
        if (!computedCache.has(path)) {
            computedCache.set(path, computed({
                get: () => common.getNestedProperty(modelValue, path, ''),
                set: (val) => common.setNestedProperty(modelValue, path, val)
            }));
        }
        return computedCache.get(path)!;
    };

    const clearCache = () => computedCache.clear();

    return { useNestedModel, clearCache };
};