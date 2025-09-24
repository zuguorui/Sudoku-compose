package com.zu.sudoku.ui.state

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.FlowCollector

class MyFlow<T>: Flow<T> {
    private val collectorList = mutableListOf<FlowCollector<T>>()
    override suspend fun collect(collector: FlowCollector<T>) {
        collectorList.add(collector)
    }


}