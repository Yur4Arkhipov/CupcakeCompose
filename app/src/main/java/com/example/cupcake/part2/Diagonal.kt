package com.example.cupcake.part2

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun Diagonal(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Layout(
        content = content,
        modifier = modifier
    ) { children, rules ->
        val placeable = children.map { child ->
            child.measure(rules)
        }

        var width = 0
        var height = 0
        var curX = 0
        var curY = 0

        placeable.forEach { placeable ->
            width = maxOf(width, curX + placeable.width)
            height = maxOf(height, curY + placeable.height)
            curX += placeable.width
            curY += placeable.height
        }

        layout(width, height) {
            var xPos = 0
            var yPos = 0

            placeable.forEach { placeable ->
                placeable.placeRelative(x = xPos, y = yPos)
                xPos += placeable.width
                yPos += placeable.height
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DiagonalColumnPreview() {
    Diagonal(
        modifier = Modifier.background(Color.LightGray.copy(0.5f))
    ) {
        Text(text = "Text1")
        Box(
            modifier = Modifier
                .size(60.dp)
                .background(Color.Green)
        )
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(Color.Blue)
        )
        Text(
            text = "Text2",
            modifier = Modifier.padding(20.dp)
        )
        Text(
            text = "Text3",
            modifier = Modifier.border(1.dp, Color.Cyan))
    }
}